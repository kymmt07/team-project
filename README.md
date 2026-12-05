# Farming Game

## Team Information

### Team Members

- Kaho Yamamoto

- Shuting Wu

- Angela Peng

- Bella Patel


---

## Project Description

### Domain

entertainment

---

## User Stories

### 1. As a player, I want to create and log in to my account to save my progress on the game. 

### 2. As a player, I want to plant flowers in my flower plots so I can make progress in the game.

### 3. As a player, I want to grow my flower from the small stage to the big stage.

### 4. As a player, I want to harvest my fully grown flowers so that they are counted in my total harvest number.

### 5. As a player, I want to see a leaderboard of harvest counts and choose 
### whether my own count is public or private,so that I can compare with others while 
### controlling what I share.

### 6. As a player, I want to view my recently harvested flowers in my personal Gallery.

---

## Use Cases

### User story 1: Login
Use Case 1
- Name: Log in to game
- Primary actor: Player
- Precondition: Game is initially loaded
- Trigger: The player inputs username and password and clicks the "login" button
- Main success scenario:
  1. Player inputs username and password.
  2. Player clicks "login" button.
  3. System checks that an account with that information exists.
  4. System finds user information.
  5. System loads main page updated with user information.
- Extension:
  - Player inputs username and password and clicks login, but there is no user with that information so an error shows.
  - Player inputs username and password and clicks signup, but there is already a user with the inputted username, so the system shows error message.
  - Player inputs a unique username and password and clicks signup, so the system creates an account with that information and displays the login page again.
- Success outcome: The main page is displayed with user information.

### User story 2: Plant flower
Use Case 2
- Name: Plant a Flower
- Primary actor: Player
- Precondition: The player has at least one empty plot in the garden.
- Trigger: The player clicks an empty plot.
- Main success scenario:
    1. Player clicks an empty plot.
    2. System shows a menu for the plot with 'Plant' as the only available action.
    3. Player clicks the 'Plant' button
    4. The menu disappears and the system shows the plot occupied by a small flower.
- Extensions:
    - 2a. Player cancels, so the plot stays empty.
    - 2b. The selected plot is not empty, so the option for 'Plant' is not available (addressed in Use Case 3)
- Success outcome: The plot contains a baby flower.


### User Story 3: Grow flower
Use Case 3
- Name: Grow a Flower
- Primary actor: Player
- Precondition: The player is logged in and viewing their farm. The plot contains a flower in the small stage.
- Trigger: The player clicks the plot containing the small flower.
- Main success scenario:
  1. System opens a menu for the plot with 'Grow' as the only available action.
  2. Player selects 'Grow'.
  3. System changes the flower from the small stage to the big stage.
  4. System displays the big flower in the same plot.
- Extensions:
  - 2a. Player dismisses the menu. System closes the menu and returns to the farm view. The use case ends.
- Success outcome: The flower in the selected plot is in the big stage.

### User Story 4: Harvest flower
Use Case 4
- Name: Harvest a Flower
- Primary actor: Player
- Precondition: The player is logged in and the selected plot has a big flower.
- Trigger: The player clicks a plot with a big flower.
- Main success scenario:
  1. Player clicks a plot with a big flower.
  2. System shows the prompt "harvest flower at plot N".
  3. Player clicks the prompt to confirm.
  4. System sets the plot to empty and adds one to the player's harvest count.
  5. System records the harvested flower in the player's Gallery, preserving its original color.
  6. System shows the updated grid and the new harvest count.
- Extensions:
  - None.
- Success outcome: The plot is empty and the player's harvest count has increased by one, and the harvested flower has been recorded in their Gallery.

### User Story 5: Leaderboard
Use Case 5
- Name: View Leaderboard
- Primary actor: Player
- Precondition: The player is logged in.
- Trigger: The player clicks "Leaderboard".
- Main success scenario:
  1. Player clicks "Leaderboard".
  2. System checks that the player has already chosen whether their harvest count is public or private.
  3. If the count is public, system uploads the player's username and current harvest count, replacing any earlier entry from this player.
  4. System gets all uploaded entries from the online leaderboard service.
  5. System sorts the entries by harvest count from highest to lowest.
  6. System shows the top three usernames and counts, the player's own harvest count, and whether it is currently Public or Private.
- Extensions:
  - 2a. The player has not chosen yet, so the system asks the player to choose Public or Private, saves the choice, and continues at step 3.
  - 3a. The upload fails (for example, no internet), so the system tells the player and continues at step 4.
  - 4a. The service cannot be reached, so the system tells the player and shows only the player's own count.
  - 6a. There are fewer than three entries, so the system shows all of them.
  - 6b. The player switches between Public and Private, so the system saves the new choice, uploads or removes the player's entry accordingly, and shows the updated leaderboard.
- Success outcome: The player sees the current top three. The player's choice is saved, and the online leaderboard matches it.

### User Story 6: Gallery
Use Case 6
- Name: View Gallery
- Primary actor: Player
- Precondition: The player is logged in and viewing their farm.
- Trigger: The player clicks "Gallery".
- Main success scenario:
  1. Player clicks the "Gallery" button.
  2. System retrieves the player's saved Gallery records.
  3. System displays up to 12 of the player's most recently harvested flowers in a 3*4 grid, preserving their harvest order.
  4. Player views their Gallery.
  5. Player clicks "Back to Farm" to return to the farm view.
- Extensions:
  - 2a. The player has not saved Gallery records, so the system displays an empty gallery.
  - 3a. The player has harvested fewer than 12 flowers, so the remaining slots remain empty.
  - 3b. If the player has harvested more than 12 flowers, only the 12 most recently harvested flowers are displayed.
- Success outcome: The player can view their most recently harvested flowers, including those collected in previous game sessions. 

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |

| Kaho | Use Case 1 |

| Bella | Use Case 2 |

| Angela | Use Case 3, Use Case 6 |

| Tiffany | Use Case 4: Harvest a Flower, Use Case 5: View Leaderboard |

---

## Entities

### User
- Instance variables:
  - name: String
  - password: String
- Methods: 
  - getName(): String
  - getPassword(): String

### UserFactory
- Methods: 
  - create(String name, String password): User

### FlowerPlot
- Instance variables:
  - status: String ("empty", "small", or "big"), starts as "empty"
- Methods:
  - getStatus(): String
  - plant(): sets status from "empty" to "small"
  - grow(): sets status from "small" to "big"
  - harvest(): sets status from "big" to "empty"

### HarvestRecord
- Instance variables:
  - username: String
  - harvestCount: int, starts at 0
  - visibility: String ("unset", "public", or "private"), starts as "unset"
- Methods:
  - getUsername(): String
  - getHarvestCount(): int
  - incrementHarvestCount(): increases the count by one
  - getVisibility(): String
  - setVisibility(String): sets the visibility

### LeaderboardEntry
- Instance variables:
  - username: String
  - harvestCount: int
- Methods:
  - getUsername(): String
  - getHarvestCount(): int

### GalleryRecord
- Instance variables:
  - username: String
  - flowers: List<Integer>, initially empty
- Class constant:
  - MAX_CAPACITY: int (12)
- Methods:
  - getUsername(): String
  - getFlowers(): List<Integer>
  - addFlower(int): adds a harvested flower by its color variant. If the number of flowers exceeds 12, removes the oldest flower.


---

## API Usage

**API Name:** Firebase Realtime Database REST API

**Documentation:** https://firebase.google.com/docs/reference/rest/database/

**How it is used in the program:** The leaderboard feature uses this API as an online scoreboard. 
  When a player chooses to participate, the program uploads the player's username and harvest count
  (a PUT request that replaces any earlier entry). When the player switches to view-only,
  the program removes the player's entry (a DELETE request). 
  To show the leaderboard, the program reads all entries (a GET request), 
  sorts them by harvest count, and displays the top three. 
  All requests are sent from the data access layer, 
  so the rest of the program does not depend on this service.

**Successfully called:** Yes. A test program wrote two entries, read them back, deleted one, and read again, 
                          and all requests returned status 200.

---

## Design Diagrams

### UML Class Diagram
![SignUp Use Case Diagram](images/signup_usecase_outline.png)
![Login Use Case Diagram](images/login_usecase_outline.png)

### Sequence Diagrams

---
## How to Run

1. Input username and password and click Sign Up to create an account
2. Re-input the same information and press Login to enter the game
3. All plots are empty to begin. Click on a plot and press the pop-up button to plant a new flower
   (click elsewhere to cancel)
4. Once you have a small flower planted, you can click on it to grow it into a bigger flower via a similar process
5. Once you have a big flower, you can do the same to harvest it
6. Click on the gallery to view up to 12 most recent flowers you've harvested. Click Back to Farm to return to the farm.
7. Click on the leaderboard to view top 3 players of most harvest count of the game, and choose whether to participate in the ranking.
---

## Notes

### Visual Project Outline
![Project Outline Diagram](images/project_outline.png)

