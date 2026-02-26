# Sudoku Game in Java


🎯 A fully-featured Sudoku game implemented in Java with a graphical user interface using JavaFX.  
The project follows object-oriented design principles, implements the MVC pattern,
and includes both file-based and database persistence.

## Features
### Gameplay
Interactive Sudoku board with an intuitive GUI

Real-time validation – cells turn <ins>green for valid</ins> or <ins>red for invalid</ins> moves

Multiple difficulty levels: Easy, Medium, and Hard


### Intelligent Solver
Built-in backtracking algorithm to generate and solve boards

Efficient recursive solution with randomized number selection

### Persistence
Save/Load to files (.sudoku format)

PostgreSQL database support for permanent storage

### Internationalization
Supports English and Polish

Switch languages on the fly without restarting

### Logging & Testing
Comprehensive logging with SLF4J + Logback

Unit tests with JUnit 5

Code coverage with JaCoCo

Static analysis with Checkstyle and PMD

## Technologies Used
Category	Technologies

Core	Java 19, Maven, JavaFX 25

Database	PostgreSQL, JDBC

Logging	SLF4J, Logback

Testing	JUnit 5, JaCoCo

Code Quality	Checkstyle, PMD

Utilities	Apache Commons Lang3


## How to Run
 Prerequisites
Java 19 or higher

Maven 3.9+

PostgreSQL (optional, for database features)


### Build and Run
# Clone the repository
git clone https://github.com/nazarkapusta228/sudoku.git

cd sudoku

### Build the project
mvn clean install

### Run the application
mvn javafx:run -pl ViewProject

### How to Play
Launch the game – The main menu will appear

Select language – Choose English or Polski

Choose difficulty – Easy, Medium, or Hard

Start playing – Fill in empty cells with numbers 1-9

Get feedback – Cells turn:

🟢 Green – valid move

🔴 Red – invalid move

Save progress – Save your game to file or database

Load previous games – Continue where you left off

💡 Tip: You can press Ctrl+S to quickly save your game!

### Testing
Run tests with Maven:


### Run all tests
mvn test

### Generate test coverage report
mvn verify
The coverage report will be available at:
target/site/jacoco/index.html

## Code Quality Commands

### Checkstyle validation
mvn checkstyle:check

### PMD static analysis
mvn pmd:check

### Generate project site with all reports
mvn site

## Contributors
                    
Nazar Kapustynskyi	   	  

Maksym Lotitskyi	       


## License
This project is licensed under the MIT License – see the LICENSE.txt file for details.


##  Acknowledgments

Łódź University of Technology – Project for PROKOM course

Instructors and colleagues – For valuable feedback

Open source community – For amazing tools and libraries


