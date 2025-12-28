package edu.virginia.sde.reviews;
// this is all the imports
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// this is our database class! if you look at our branches we actually had three databaes at first but we ran into problemns
// when doing the my reviews screen because we have trouble accessing user and courses
public class EducationDatabase {
    // these are the instance variables which si the same for all databases usually
    private static final String DEFAULT_DATABASE_FILE = "education.db";
    private final String databaseFilename;
    private Connection connection;
    private static EducationDatabase instance;

    // contructors!
    public EducationDatabase(String databaseFilename) throws SQLException {
        this.databaseFilename = databaseFilename;
        System.out.println("Connecting to " + databaseFilename + "...");
        connect();
        createTablesIfNeeded();
        System.out.println("created a new education database");
    }

    public EducationDatabase() throws SQLException {
        this(DEFAULT_DATABASE_FILE);
    }

    //this is for getinstance to keep the database singleton
    public static synchronized EducationDatabase getInstance() throws SQLException {
        // if not instance then make instance
        if (instance == null) {
            instance = new EducationDatabase(DEFAULT_DATABASE_FILE);
        }
        // otherwise just return current isntance
        return instance;
    }

    // BASIC DATABASE METHODS

    // connect method!
    // the PRAGMA foreign keys are on here!
    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            throw new IllegalStateException("The database connection is already active");
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFilename);
        PreparedStatement preparedStatement = connection.prepareStatement("PRAGMA foreign_keys=ON");
        preparedStatement.execute();

        connection.setAutoCommit(false);
        System.out.println("connection successful");
    }

    // disconnect() method is the same for all of our databases I think!
    public void disconnect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalStateException("Connection is already closed");
        }
        connection.close();
        System.out.println("connection was closed successfully");
    }

    // commit()
    public void commit() throws SQLException {
        if (connection.isClosed()) {
            throw new IllegalStateException("Connection is already closed");
        }
        connection.commit();
    }

    // rollback()
    public void rollback() throws SQLException {
        if (connection.isClosed()) {
            throw new IllegalStateException("Connection is already closed");
        }
        connection.rollback();
    }

    // CREATE TABLES IF NEEDED (all three tables)
    public void createTablesIfNeeded() throws SQLException {
        createUsersTable();
        createCoursesTable();
        createCourseReviewsTable();
        System.out.println("All 3 tables were created successfully!");
    }

    //USER DATABASE
    // username STRING UNIQUE NOT NULL
    // password STRING NOT NULL
    public void createUsersTable() throws SQLException {
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
                CREATE TABLE IF NOT EXISTS Users (
                    Username TEXT PRIMARY KEY UNIQUE NOT NULL,
                    Password TEXT NOT NULL
                ) STRICT;
                """)) {
            preparedStatement.executeUpdate();
            commit();
        }
    }

    // all methods for the USER TABLE

    // this is for adding NEW USER!
    public void addNewUser(String username, String password) throws SQLException {
        String sqlInsert = "INSERT INTO Users(Username, Password) VALUES(?, ?);";
        if (connection.isClosed()) {
            throw new IllegalStateException("Connection is already closed");
        }
        // prepared statement
        try (PreparedStatement pstatmt = connection.prepareStatement(sqlInsert)) {
            // setting appropriate things
            pstatmt.setString(1, username);
            pstatmt.setString(2, password);
            // execute update
            pstatmt.executeUpdate();
            // commit
            commit();
        } catch (SQLException e) {// catch the exception
            // rollback
            rollback();
            // print this!
            System.out.println(e.getMessage());
            throw e;
        }
    }


    // this is for authenticatingUser
    public boolean authenticateUser(String username, String password) throws UsernameNotFoundException, PasswordMismatchException{
        // going the prepareed statement
        try(PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM Users WHERE Username = ?"
        )) {
            preparedStatement.setString(1,username);
            ResultSet rs = preparedStatement.executeQuery();

            if (!rs.next()){
                throw new UsernameNotFoundException("Username not found.");
            }

            String storedPassword = rs.getString("Password");
            if(!storedPassword.equals(password)){
                throw new PasswordMismatchException("Incorrect Password");
            }

            return true;
        } catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    // checking if username is taken!
    public boolean isUserNameTaken(String username){
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
                SELECT * FROM Users WHERE Username = ?
                """
        )) {
            // setting appropriate arguments
            preparedStatement.setString(1,username);
            ResultSet rs = preparedStatement.executeQuery();
            return rs.next();
        } catch (SQLException e){ // catches the Exception!
            return false;
        }
    }

    //METHODS FOR THE ACTUAL COURSES Table:
    //________________________________________________

    // this is the create table method! Here I will creat the tables with the following entries
    public void createCoursesTable() throws SQLException {
        // creating a table with the exact same columns as in the homework doc
        // am using this extra thing for the course id as the primary key since the other fields aren't unique per course
        String sqlCreateTableHere = """
            CREATE TABLE IF NOT EXISTS Courses (
                course_id INTEGER PRIMARY KEY AUTOINCREMENT,
                subject_mnemonic TEXT NOT NULL,
                course_number INTEGER NOT NULL,
                course_title TEXT NOT NULL,
                average_rating REAL DEFAULT NULL  -- REAL is used for floating-point numbers
            );
            """;
        try (Statement statmt = connection.createStatement()) {
            // execute create table
            statmt.execute(sqlCreateTableHere);
            commit();
        } catch (SQLException e) { // catching SQL exception
            rollback();
            // i am throwing e again so i can see it (and this is how it was done in the slides)
            throw e;
        }
    }


    // this checks if the course exists so I can make sure if there is not duplicate
    public boolean courseExists(String subjectMnemonic, int courseNumber, String courseTitle) throws SQLException {
        String sqlQuery = "SELECT COUNT(*) FROM Courses WHERE subject_mnemonic = ? AND course_number = ? AND course_title = ?;";
        try (PreparedStatement pstatmt = connection.prepareStatement(sqlQuery)) {
            // setting all the varaibles
            pstatmt.setString(1, subjectMnemonic.toUpperCase());
            pstatmt.setInt(2, courseNumber);
            pstatmt.setString(3, courseTitle);
            ResultSet rs = pstatmt.executeQuery();
            if (rs.next()) {
                // theres a matching course so the course does exist
                return rs.getInt(1) > 0;
            }
            // if not there is not course
            return false;
        } catch (SQLException e) {
            System.out.println("Error checking if course exists: " + e.getMessage());
            throw e;
        }
    }

    // this function takes care of the add functionality!
    // for adding the person needs to provide all these fields to add and they must be valid
    public void addCourse(String subjectMnemonic, int courseNumber, String courseTitle) throws SQLException {
        // Check if the course already exists to avoid duplicates
        if (courseExists(subjectMnemonic, courseNumber, courseTitle)) {
            throw new SQLException("Course already exists!");
        }
        // I have this line here so it prints to the terminal to see if this method is even being called!
        System.out.println("Trying to add this course here: " + subjectMnemonic + ", " + courseNumber + ", " + courseTitle);
        // using command for inserting
        String sqlForInserting = """
        INSERT INTO Courses (subject_mnemonic, course_number, course_title) VALUES (?, ?, ?);
        """;
        try (PreparedStatement pstatmt = connection.prepareStatement(sqlForInserting)) {
            //we have to have the menmonic in upper case
            pstatmt.setString(1, subjectMnemonic.toUpperCase());
            pstatmt.setInt(2, courseNumber);
            pstatmt.setString(3, courseTitle);
            pstatmt.executeUpdate();
            commit();
            // printing this out to the terminal so I see it (helped me debug!)
            System.out.println("Course was added successfully, yay!");
        } catch (SQLException e) { // catching SQL exception!
            rollback();
            System.out.println("Error adding course: " + e.getMessage());
            throw e;
        }
    }

    // this is the search courses that I will use for the search bar!
    public ResultSet searchCourses(String subjectMnemonic, String courseNumber, String courseTitle) throws SQLException {
        // I am using string builder here because I want to be able to add on to it!
        StringBuilder myQuery = new StringBuilder("SELECT * FROM Courses WHERE 1=1 ");

        // Add all of these based oen the what we have in the parameters and not
        if (subjectMnemonic != null && !subjectMnemonic.isEmpty()) {
            myQuery.append("AND UPPER(subject_mnemonic) LIKE ? ");
        }
        if (courseNumber != null && !courseNumber.isEmpty()) {
            myQuery.append("AND CAST(course_number AS TEXT) LIKE ? ");
        }
        if (courseTitle != null && !courseTitle.isEmpty()) {
            myQuery.append("AND UPPER(course_title) LIKE ? ");
        }

        // prepared statement
        PreparedStatement pstatmt = connection.prepareStatement(myQuery.toString());
        // getting the index
        int parameterIndex = 1;

        // this is for the searching
        //menmonic
        if (subjectMnemonic != null && !subjectMnemonic.isEmpty()) {
            pstatmt.setString(parameterIndex++, "%" + subjectMnemonic.toUpperCase() + "%");
        }
        // course number
        if (courseNumber != null && !courseNumber.isEmpty()) {
            pstatmt.setString(parameterIndex++, "%" + courseNumber + "%");
        }
        // title
        if (courseTitle != null && !courseTitle.isEmpty()) {
            pstatmt.setString(parameterIndex++, "%" + courseTitle.toUpperCase() + "%");
        }

        // this is for debuggin I am jsut logging
        System.out.println("Executing this query: " + myQuery.toString());

        // returning!
        return pstatmt.executeQuery();
    }

    // update Course average rating for a course given the course ID
    public void updateCourseAverageRating(int courseID) throws SQLException {
        // this is the string for the SQL query
        String sqlQuery = """
        SELECT ROUND(AVG(Rating),2) as AverageRating FROM Reviews WHERE CourseID = ?;
        """;
        // this for actually updating
        String sqlUpdate = """
        UPDATE Courses SET average_rating = ? WHERE course_id = ?;
        """;
        try (PreparedStatement pstatmt = connection.prepareStatement(sqlQuery);
             PreparedStatement updatePstatmt = connection.prepareStatement(sqlUpdate)) {
            pstatmt.setInt(1, courseID);
            ResultSet rs = pstatmt.executeQuery();
            if (rs.next()) {
                // this is for getting the average rating
                double currentAverageRating = rs.getDouble("AverageRating");
                updatePstatmt.setDouble(1, currentAverageRating);
                updatePstatmt.setInt(2, courseID);
                updatePstatmt.executeUpdate();
                // comitting
                commit();
            }
            else {
                // if not average rating not then we just
                updatePstatmt.setNull(1, Types.DOUBLE);
                updatePstatmt.setInt(2, courseID);
                updatePstatmt.executeUpdate();
                // commit
                commit();
            }
        } catch (SQLException e) {
            // catch SQL error
            rollback();
            // print the messge
            System.out.println(e.getMessage());
            // throw e
            throw e;
        }
    }

    // this is for getting the couse average rating! I use this to set the average rating and display it in the
    // course reviews face
    public double getCourseAverageRating(int courseID) throws SQLException {
        // this is for selecitng tht eaverage raitng
        String sqlSelect = "SELECT average_rating FROM Courses WHERE course_id = ?;";
        try (PreparedStatement pstatmt = connection.prepareStatement(sqlSelect)) {
            // setting approrpirate parameters
            pstatmt.setInt(1, courseID);
            ResultSet rs = pstatmt.executeQuery();
            if (rs.next()) {
                // get the double from it
                return rs.getDouble("average_rating");
            } else {
                // if not that means there is not course with that ID so thats a problme, let thme know!
                throw new SQLException("Course not found with this ID: " + courseID);
            }
        } catch (SQLException e) {
            // catch the SQL exception
            System.out.println("Error getting course average rating here, message is here: " + e.getMessage());
            throw e;
        }
    }



    // this is a method for getting the course ID
    public int getCourseID(String subjectMnemonic, int courseNumber, String courseTitle) throws SQLException {
        // this is the query
        String sqlGetCourseID = """
        SELECT course_id
        FROM Courses
        WHERE subject_mnemonic = ? AND course_number = ? AND course_title = ?;
        """;

        // this is the preparedstarmenet
        try (PreparedStatement pstatmt = connection.prepareStatement(sqlGetCourseID)) {
            // set the ?
            pstatmt.setString(1, subjectMnemonic.toUpperCase());
            pstatmt.setInt(2, courseNumber);
            pstatmt.setString(3, courseTitle);

            // excute the query
            try (ResultSet resultSet = pstatmt.executeQuery()) {
                if (resultSet.next()) {
                    // get the course ID
                    return resultSet.getInt("course_id");
                } else {
                    //
                    throw new SQLException("No course found with these exact details.");
                }
            }
        } catch (SQLException e) {
            // catch the exception!
            System.out.println("Error retrieving course ID and error here: " + e.getMessage());
            // throw exception
            throw e;
        }
    }

    //get the course by the course ID
    public Course getCourseByID(int courseID) throws SQLException {

        // get all of the detials of the course based on the course id
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
                SELECT subject_mnemonic, course_number, course_title, average_rating FROM Courses WHERE course_id = ?
                """
        )) {
            // set ot up!
            preparedStatement.setInt(1,courseID);
            ResultSet rs = preparedStatement.executeQuery();
            String subject_mnemonic = rs.getString("subject_mnemonic");
            Integer course_number = rs.getInt("course_number");
            String course_title = rs.getString("course_title");
            Long average_rating = rs.getLong("average_rating");

            // make a new course!
            return new Course(subject_mnemonic, course_number, course_title,average_rating);
        }
    }

    // Creating the course reviews tables
    private void createCourseReviewsTable() throws SQLException {
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
                CREATE TABLE IF NOT EXISTS Reviews (
                ID INTEGER PRIMARY KEY AUTOINCREMENT,
                Username TEXT NOT NULL,
                CourseID INTEGER NOT NULL,
                Rating INTEGER NOT NULL CHECK(Rating >= 1 AND RATING <= 5),
                Comment TEXT,
                Timestamp TEXT NOT NULL,
                FOREIGN KEY (Username) REFERENCES users(username),
                FOREIGN KEY (CourseID) REFERENCES courses(course_id), 
                UNIQUE(CourseID, Username)
                ) STRICT;
                """)) {
            preparedStatement.executeUpdate();
        }

    }


    // add review method!
    public void addReview(String username, int courseID, int rating, String comment) throws SQLException{
        // inserting review
        try(PreparedStatement reviewInsert = connection.prepareStatement("""
                INSERT INTO Reviews(Username, CourseID, Rating, Comment, Timestamp)
                   VALUES(?, ?, ?, ?, ?);"""
        )) {
            reviewInsert.setString(1, username);
            reviewInsert.setInt(2, courseID);
            reviewInsert.setInt(3, rating);
            reviewInsert.setString(4, comment);
            reviewInsert.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            reviewInsert.executeUpdate();
            // updating the course average rating
            updateCourseAverageRating(courseID);
            // commit
            commit();
        }

    }


    //delete the review!
    public void deleteReview(String username, int courseID) throws SQLException{
        // preparedStatement
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
            DELETE FROM Reviews WHERE Username = ? and CourseID = ?;
        """)){
            preparedStatement.setString(1, username);
            preparedStatement.setInt(2, courseID);
            // execute update
            preparedStatement.executeUpdate();
            // commit
            commit();
        } catch (SQLException e){
            // catching SQL exception
            e.printStackTrace();
            System.out.println("error deleting review");
        }
        // updating the course avereage rating because once we deltate the review we need to
        updateCourseAverageRating(courseID);
    }

    // to reviews we need to eedit
    public void editReview(String username, int courseID, int rating, String comment) throws SQLException{
        // exceute the query
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
                UPDATE Reviews SET Rating = ?, Comment = ?, Timestamp = ? WHERE Username = ? AND CourseID = ?;
                """)){
            preparedStatement.setInt(1,rating);
            preparedStatement.setString(2,comment);
            preparedStatement.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            preparedStatement.setString(4,username);
            preparedStatement.setInt(5,courseID);

            preparedStatement.executeUpdate();
            // commit
            commit();
        }
        //update the average rating
        updateCourseAverageRating(courseID);
    }



    //this method is working, the above one is not
    public boolean checkIfUserReviewExists(String username, int courseID) throws SQLException {
        // see if a review exist
        try (PreparedStatement preparedStatement = connection.prepareStatement("""
            SELECT COUNT(*) AS count FROM Reviews WHERE Username = ? AND CourseID = ?;
        """)) {
            System.out.println("successfuly reached the checkifuserreviewexists metohd");
            // set all paremeters here
            preparedStatement.setString(1, username);
            preparedStatement.setInt(2, courseID);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    int countHere = rs.getInt("count");
                    System.out.println("The query executed successfully, here is count: " + countHere);
                    return countHere > 0;
                }
                System.out.println("The query executed, but nothing found.");
                return false;
                // so review doesn't exist
            }

        } catch (SQLException e) {
            // needed to debug we needed to print all of this so we just left it
            System.err.println("SQL Exception occurred in  this method checkIfUserReviewExists:");
            System.err.println("The message: " + e.getMessage());
            System.err.println("The SQL State: " + e.getSQLState());
            System.err.println("The error Code: " + e.getErrorCode());
            throw e;
        } catch (Exception e) { // catching other exception
            // printing error here
            System.err.println("Unexpected exception occurred in this method, called checkIfUserReviewExists:");
            e.printStackTrace();
            throw new SQLException("Unexpected exception in this method, called checkIfUserReviewExists, this is the message:", e);
        }
    }

    //returns all reviews of one course
    public List<Review> getReviewsByCourse(int courseID) throws SQLException{
        List<Review> reviews = new ArrayList<>();
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
                SELECT Username, Rating, Comment, Timestamp FROM Reviews WHERE CourseID = ?
                """
        )) {
            preparedStatement.setInt(1,courseID);
            ResultSet rs = preparedStatement.executeQuery();

            while(rs.next()) {
                String username = rs.getString("Username");
                Integer rating = rs.getInt("Rating");
                String comment = rs.getString("Comment");
                // debugging CHANGE
                long timestampLong = rs.getLong("Timestamp");
                Timestamp timestamp= new Timestamp(timestampLong);
                //Timestamp timestamp = rs.getTimestamp("Timestamp");

                reviews.add(new Review(username,courseID,rating,comment,timestamp));
            }
            return reviews;
        }
    }


    // this gets the uver review! We use this if the review even exists
    // need this for reviews screen and my rerviews
    public Review getUserReview(String username, int courseID) throws SQLException {
        String sqlQuery = "SELECT Rating, Comment, Timestamp FROM Reviews WHERE Username = ? AND CourseID = ?";
        // gdo stattemenet
        try (PreparedStatement statmt = connection.prepareStatement(sqlQuery)) {
            statmt.setString(1, username);
            statmt.setInt(2, courseID);
            ResultSet rs = statmt.executeQuery();
            if (rs.next()) {
                // get all the things from the columns
                int rating = rs.getInt("Rating");
                String comment = rs.getString("Comment");
                long time = rs.getLong("Timestamp");
                Timestamp timestamp = new Timestamp(time);
                // this helped me debug
                System.out.println("The retrieved Timestamp: " + timestamp);
                // return a review object
                return new Review(username, courseID, rating, comment, timestamp);
            }
        } catch (SQLException e) {
            // cathing exception
            System.err.println("Error getting the user review: " + e.getMessage());
            throw e;
        }
        return null;
    }

    //returns all reviews of one user (used for my reviews!)
    public List<Review> getReviewsByUser(String username) throws SQLException {
        // herers all reviews
        List<Review> allReviews = new ArrayList<>();
        //this is the statement to execute
        try (PreparedStatement preparedStatement = connection.prepareStatement("""
                SELECT CourseID, Rating, Comment, Timestamp FROM Reviews WHERE Username = ?
                """
        )) {
            preparedStatement.setString(1, username);
            ResultSet rs = preparedStatement.executeQuery();

            while (rs.next()) {
                // rettruieve all;
                Integer courseID = rs.getInt("CourseID");
                Integer rating = rs.getInt("Rating");
                String comment = rs.getString("Comment");
                long timestampLong = rs.getLong("Timestamp");
                Timestamp timestamp= new Timestamp(timestampLong);
                // add to all reviews
                allReviews.add(new Review(username, courseID, rating, comment, timestamp));
            }
            return allReviews;
        }
    }

}
