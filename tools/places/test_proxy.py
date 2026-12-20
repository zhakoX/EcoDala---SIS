import sqlite3
import unittest

from proxy import named_service, parent_candidate, Failure, matches, reserve, result, search


class ContractTest(unittest.TestCase):
    def test_category_gate(self):
        for topic, label in [
            ("recycling", "Пункты приёма вторсырья"), ("paper", "Приём макулатуры"),
            ("plastic", "Приём пластика"), ("glass", "Приём стеклотары"),
            ("battery", "Сбор батареек"), ("electronics", "Утилизация электроники"),
            ("clothes", "Пункты приема одежды"), ("water", "Питьевые фонтанчики"),
            ("toilet", "Общественные туалеты")
        ]:
            self.assertTrue(matches(topic, label), label)
        for label in ["Доставка питьевой воды", "Продажа фонтанов", "Питьевая вода"]:
            self.assertFalse(matches("water", label))
        self.assertFalse(matches("battery", "Магазины батареек"))
        self.assertFalse(matches("paper", "Приём вторсырья"))

    def test_missing_category_never_calls_places(self):
        calls = []

        def fetch(path, **params):
            calls.append(path)
            return {"items": [{"id": "11", "name": "Алматы"}]}

        self.assertTrue(search(fetch, "paper", 1)["unmatched"])
        self.assertEqual(len(calls), 2)

    def test_bounds_ids_dedup_and_paging(self):
        branch = dict(id="31", type="branch", name="test", point=dict(lat=43.2, lon=76.9),
                      rubrics=[dict(id="21")])

        def fetch(path, **params):
            if path.endswith("region/search"):
                return {"items": [dict(name="Алматы", id=11)]}
            self.assertEqual(params["region_id"], "11")
            if path.endswith("rubric/list"):
                return {"items": [dict(rubrics=[dict(name="Приём стеклотары", id="21")])]}
            self.assertEqual(params["page_size"], 10)
            self.assertEqual(params["rubric_id"], "21")
            return {"total": 200, "items": [branch, branch, dict(branch, id="32", rubrics=[]),
                    dict(branch, id="33", point=dict(lat=45, lon=77)), dict(branch, id="34", type="building")]}

        page = search(fetch, "glass", 1)
        self.assertEqual([r["id"] for r in page["items"]], ["31"])
        self.assertTrue(page["more"])
        self.assertFalse(search(fetch, "glass", 5)["more"])

    def test_parent_rubric_needs_service_evidence(self):
        self.assertTrue(parent_candidate("battery", "Утилизация отходов и переработка вторсырья"))
        self.assertFalse(named_service("battery", "Пункт приёма вторсырья"))
        self.assertTrue(named_service("battery", "Контейнер для сбора батареек"))
        self.assertFalse(named_service("water", "Фонтан"))
        self.assertFalse(named_service("water", "Продажа питьевых фонтанчиков"))
        self.assertTrue(named_service("water", "Питьевой фонтанчик"))
        self.assertFalse(named_service("toilet", "Биотуалет"))

    def test_text_selector_and_branch_must_agree(self):
        def fetch(path, **params):
            if path.endswith("region/search"):
                return {"items": [dict(name="Алматы", id=11)]}
            if path.endswith("rubric/list"):
                return {"items": [dict(rubrics=[dict(name="Туалеты", id="21")])]}
            self.assertEqual(params["page_size"], 10)
            self.assertNotIn("rubric_id", params)
            self.assertEqual("Общественные туалеты", params["q"])
            item = dict(id="31", type="branch", name="Общественный туалет",
                        point=dict(lat=43.2, lon=76.9), rubrics=[dict(id="21")])
            return {"total": 3, "items": [item, dict(item, id="32", name="Магазин"),
                    dict(item, id="33", rubrics=[dict(id="99")])]}
        self.assertEqual(["31"], [p["id"] for p in search(fetch, "toilet", 1)["items"]])

    def test_limits_and_errors(self):
        with self.assertRaises(Failure):
            result({"meta": {"code": 403}})
        db = sqlite3.connect(":memory:")
        for i in range(900):
            reserve(db, "regions", i)
        with self.assertRaises(Failure):
            reserve(db, "regions", 901)
        reserve(db, "places", 902)
        reserve(db, "regions", 32 * 86400)
        db.close()


if __name__ == "__main__":
    unittest.main()
