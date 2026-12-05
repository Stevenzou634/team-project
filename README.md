# Azimuth

## Astronomy Tracking App

### Team Members
- James Fu
- Laien Zou
- Austin Zhang
- Sachkeerat Chhina

---

## Project Description

### Astronomy

Hobbyist star trackers face two primary challenges:
1. The existence of the earth’s curvature means that the visibility and location of certain celestial objects require tools to predict.
2. Weather conditions heavily impact the ability of precision tools to get a clean picture of these objects.


   As such, this app seeks to accomplish two primary tasks:

-  Allow hobbyists to see which celestial objects will be visible from which parts of a planet from certain points in time.

-  Allow hobbyists to see weather forecasts and historical climate data at those locations at those times in order to make informed decisions as to whether they are likely able to get a clean picture.


---

## User Stories

- As a casual stargazer, I want to know which celestial bodies will be visible from a specific location at a given time.


- As a prepared astrophotographer, I want to know whether a certain celestial body will be visible at a location at time and save it.


- As an astrophotographer I want to be able to know which bodies will be bright enough for me to see during my session.


- As an inexperienced stargazer, I want to know where to look into the sky to see a certain celestial object.


- As a beginner astronomer, I want to learn basic information about the celestial objects I find so that I can better understand what I am observing.



---

## Use Cases

### Use Case 1
#### User Sign-up
1. The user enters a username
2. The user enters a password twice
3. If the username exists, the system alerts the user
4. If the password does not match, the system alerts the user
5. If the username does not exist and the password matches, the system creates the user but does not log them in.

### Use Case 2
#### User Logs in
1. The user enters a username and password
2. If the username exists in the system and the passwords match, then the system shows that the user is logged in
3. If there is no such username, the system alerts the user
4. If the password doesn’t match the one in the system, the system alerts the user

### Use Case 3
#### User Logs out
1. The user logs out through UI
2. The system shows the user is logged out

### Use Case 4
#### User wants the best time of a selected celestial object for a given location
1. The user inputs the name of the celestial object they want to observe and specifies a time range and location.
2. If the celestial object is not recognized or supported, the system alerts the user.
3. Otherwise, the system retrieves necessary astronomical information about selected object.
4. The system determines the times within the specified search criteria where the object meets the visibility requirements.
5. If no suitable viewing opportunities are found, the system informs the user.
6. Otherwise, the system displays the suggested viewing times.


### Use Case 5
#### User wants celestial objects with the given location and time
1. The user inputs the location and time at which they want to observe celestial objects.
2. If the location or time is invalid, the system alerts the user.
3. Otherwise, the system determines the positions of supported celestial objects relative to the user's location at the specified time.
4. The system identifies which celestial objects meet the visibility requirements.
5. If no celestial objects meet the requirements, the system informs the user that none were found.
6. Otherwise, the system displays a list of visible celestial objects.


### Use Case 6
#### User interacts with list of results that they saved
1. The logged-in user chooses to view their saved results through the UI.
2. The system retrieves the saved results associated with the user's account.
3. If the user has no saved results, the system informs the user that their saved results list is empty.
4. Otherwise, the system displays the user's saved results.
5. The user selects a saved result from the list.
6. The system displays the information associated with the selected result.

### Use Case 7
#### User uploads a photo of a body
1. The logged-in user opens the Upload page through the UI.
2. The user selects an image file from their computer.
3. The user enters the title, the celestial object shown, and the date the photo was taken.
4. The user submits the photo.
5. If no file is selected or the file is not a supported image (JPG or PNG), the system shows an error message.
6. If the title or celestial object is empty, the system shows an error message.
7. If the date taken is in the future, the system shows an error message.
8. Otherwise, the system saves the photo under the user's account and confirms that it was uploaded.
9. The uploaded photo then appears on the Explore page.

### Use Case 8
#### User browses photos on the Explore page
1. The logged-in user opens the Explore page through the UI.
2. The system retrieves all users who have shared photos, along with their photos.
3. If no one has shared photos yet, the system informs the user that there is nothing to explore yet.
4. Otherwise, the system displays each user with their photos, newest first. Each photo shows its title, the celestial object shown, and the date it was taken.
5. The user selects a photo.
6. The system displays the full-size photo with its details.
7. If a photo cannot be loaded, the system shows a placeholder and an error message instead of the image.


---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| James Fu | Search for a celestial object's data using NASA Horizons API and convert it into EphemerisData Object|
| Laien Zou | Sign up, log in, log out, upload photos and browse the Explore page |
| Austin Zhang | Save results and observing locations to the user page|
| Sachkeerat Chhina | Check whether a celestial object is visible from a location |

---

## Entities

### QueryObject (abstract)
Stores what the user asks for: where and when they want to observe.
- `observerLocation: ObserverLocation`: where the user wants to observe
- `observerTime: ZonedDateTime`: when the user wants to observe, including the time zone

### LocationQuery extends QueryObject
"What can I see from this location at this time?"
- `minAltitude: double`: only objects at least this many degrees above the horizon are shown

### ObjectQuery extends QueryObject
"Where is this object from this location at this time?"
- `celestialBody: String`: name of the celestial object to track

### ObserverLocation
A place on Earth where the user observes from.
- `latitude: double`: in degrees, from -90 to 90 (north is positive)
- `longitude: double`: in degrees, from -180 to 180 (east is positive)

**Methods:**
- `isValid(): boolean`: returns true if latitude is in [-90, 90] and longitude is in [-180, 180]

### TrackedLocation
The result of a query: all tracked objects for one location and time, plus the weather there.
For an `ObjectQuery`, the list contains a single object.
- `location: ObserverLocation`: the observer's location
- `time: ZonedDateTime`: the time this result was calculated for
- `weather: Weather`: the weather at that location and time
- `trackedObjects: List<TrackedObject>`: the objects calculated for this location

**Methods:**
- `getVisibleObjects(minAltitude: double): List<TrackedObject>`: returns only the objects at least `minAltitude` degrees above the horizon

### TrackedObject
The calculated position of one celestial object at a given time and location.
- `objectName: String`: name of the object
- `objectElevation: double`: angle above the horizon, in degrees (negative = below the horizon)
- `objectAzimuth: double`: compass direction, in degrees (0° = North, 90° = East)

**Methods:**
- `isVisible(minAltitude: double): boolean`: returns true if `objectElevation` is at least `minAltitude`

### Weather
The weather at one location and time, from the Open-Meteo Forecast API.
- `cloudCover: double`: total cloud cover, in %; the most important factor for astrophotography
- `precipitationProbability: double`: chance of rain or snow, in %
- `humidity: double`: relative humidity, in %; high humidity can fog up lenses
- `temperature: double`: in °C
- `windSpeed: double`: in km/h; strong wind shakes the telescope

### User
A registered user and the results they have saved.
- `username: String`
- `password: String`
- `savedLocations: List<TrackedLocation>`: results this user has saved

**Methods:**
- `saveLocation(result: TrackedLocation): void`: adds a result to the saved list
- `removeLocation(result: TrackedLocation): void`: removes a result from the saved list


---

## API Usage

### NASA JPL Horizons API

**Documentation:** https://ssd-api.jpl.nasa.gov/doc/horizons.html

**How it is used in the program:**
- Gets the position (elevation and azimuth) of solar system objects — planets, the Sun and the Moon — as seen from the user's location at a given time.
- Stars are not covered by Horizons; their positions are computed locally from catalog RA/Dec values.
- No API key is required. The response is JSON, with the ephemeris table as text between `$$SOE` and `$$EOE` markers, which we parse.


### Open-Meteo Weather Forecast API

**Documentation:** https://open-meteo.com/en/docs

**How it is used in the program:**
- Gets the hourly forecast (cloud cover, precipitation probability, humidity, temperature, wind speed) for the user's location and viewing time, up to 16 days ahead.
- Used to judge whether conditions are good enough for astrophotography.
- No API key is required for non-commercial use.


---

## Design Diagrams

### UML Class Diagram

![UML Class Diagram](images/entities.png)

### Sequence Diagrams

---

## How to Run

### Requirements
- Java 11 or later (JDK)
- IntelliJ IDEA (recommended) or any IDE with Maven support
- An internet connection (the app uses the NASA JPL Horizons and Open-Meteo APIs; no API keys are needed)

### Running the app
1. Clone the repository to your IDE:
2. Open the project folder in IntelliJ IDEA. It will be detected as a Maven project.
3. Reload Maven (Maven tool window → Reload) so dependencies are downloaded.
4. Run `src/main/java/app/Main.java`.

### Running the tests
Right-click `src/test/java`, and then click **Run 'All Tests'**

---

## Notes

### Sample data on the Explore page
The Explore page shows 8 sample posts (`src/main/resources/explore/mock_posts.csv`).
The posts are shown under our team members' names as sample data; the photos were not taken by us.
All sample photos are from NASA. NASA images are generally not copyrighted, and we credit each one below.

### Image Credits
| File | Subject | NASA ID | Credit |
|------|---------|---------|--------|
| `sun.jpg` | Sun | GSFC_20171208_Archive_e001435 | NASA Goddard / SDO |
| `moon.jpg` | Moon | 201408100002HQ | NASA/Bill Ingalls |
| `mercury.jpg` | Mercury | PIA10197 | NASA/JHUAPL/Carnegie Institution of Washington |
| `mars.jpg` | Mars | PIA01591 | Steve Lee, Jim Bell, Mike Wolff, and NASA |
| `jupiter.jpg` | Jupiter and Io | PIA09235 | NASA/JHUAPL/SwRI |
| `saturn.jpg` | Saturn | PIA14609 | NASA/JPL-Caltech/SSI |
| `neptune.jpg` | Neptune | PIA02219 | NASA/JPL |
| `oberon.jpg` | Oberon (moon of Uranus) | PIA00034 | NASA/JPL |

Images are in `src/main/resources/explore/images/`.