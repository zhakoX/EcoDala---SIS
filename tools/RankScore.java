import com.ecodala.core.domain.model.*;
import java.io.*;
import java.time.*;
import java.util.*;

// Receives only account indices and scoring inputs. Use the compiled Android domain logic.
class RankScore {
    public static void main(String[] args) throws Exception {
        List<List<WasteSubmission>> accounts = new ArrayList<>();
        for (int i = 0; i < Integer.parseInt(args[0]); i++) accounts.add(new ArrayList<>());
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        for (String line; (line = input.readLine()) != null;) {
            String[] fields = line.split(" ");
            var submissions = accounts.get(Integer.parseInt(fields[0]));
            var type = WasteType.valueOf(fields[1]);
            int count = Integer.parseInt(fields[2]);
            String unit = fields[3];
            String date = Instant.parse(fields[4]).atOffset(ZoneOffset.ofHours(5)).toLocalDate().toString();
            int points = EcoRatingCalculator.INSTANCE.pointsForWaste(type, count, unit);
            submissions.add(new WasteSubmission(Integer.toString(submissions.size()), fields[0], type,
                count, unit, null, null, points, date));
        }
        for (var entries : accounts) System.out.println(new RecyclingProgress(entries).getTotalPoints());
    }
}
