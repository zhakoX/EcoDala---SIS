# My EcoDala guide

EcoDala helps people find recycling points in Almaty. I can open the map, search for a place, and see its details. The app has English, Russian and Kazakh text. It has light and dark colors.

## How the map works

The screen shows data. The ViewModel keeps the state. The repository gets places from OpenStreetMap. Retrofit sends a web request. Moshi reads the JSON answer. Each place has an ID. The detail screen uses this ID to show the right place.

When the app waits, it shows a loading message. If the request fails, I can try again. I can turn off the internet to test this. I can rotate the phone and check my search.

## How the parts connect

Koin creates the objects. The app starts Koin once. A ViewModel gets a repository in its constructor. The screen can use the same ViewModel after I rotate the phone.

Firebase handles email and password accounts. Each user has a private list in Firestore. I can add a record, change its note, and delete it. A listener tells the app when the list changes. I can take a photo and choose the waste type myself. I must show what I tested. I can use the course table to find work that still needs a test.

## Practice before the defense

- Open a list. Open one item. Go back.
- Trace one click from a screen to its ViewModel.
- Show where the app reads JSON and builds a recycling point.
- Show the Koin module and explain why the HTTP client is shared.
- Explain loading, empty, data and error states with a real example.
- Make a small change and explain it without AI.

## A short defense script

1. EcoDala shows recycling places in Almaty. I open the list, choose a real place and go back.
2. I search for a place. If there is no match, the app shows an empty list. If loading fails, I can try again.
3. The screen sends a click to the ViewModel. The ViewModel holds the screen state. The repository reads data. Koin gives the repository to the ViewModel.
4. I choose Walk, Bike or Car. The app asks before it sends an approximate start. It shows a route for that mode. The travel time can change.
5. I take a photo and choose a material. I can say no to camera permission. When I turn the phone, the form keeps the material and photo.
6. I sign in with Firebase. Firestore stores my entries under my user ID. Its rules let me read and change my own data.
7. I save a preferred unit in Settings. A new form starts with that unit. I can change it for one submission.

| Question | My short answer |
|---|---|
| What is a DTO? | It is the shape of the data from the server. The repository changes it into the shape the app uses. |
| Where is the password stored? | Firebase handles the account. The app does not save the password. |
| What happens on rotation? | Android makes the screen again. The ViewModel keeps its state. |
| What does a listener do? | It tells the screen when data changes. |
| What does one Koin single mean? | The app shares one instance of that object. |

For a live change, choose a label or a form value. Show the result on the emulator and explain which file you changed.
