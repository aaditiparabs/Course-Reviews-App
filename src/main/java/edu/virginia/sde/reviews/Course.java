//from october 29 code example
//for now i kept most things unchanged but we can delete the parts that we dont really need like meeting time, section number
// REFACTORING COURSESS CLASS TO MAKE THE COURSE SEARCH SCENE WORK

// we have to make the course object for it to work with java FX stuf very much!
package edu.virginia.sde.reviews;

// this is because I am using the attributes are the java fx properties
import javafx.beans.property.*;

public class Course {
    // adding properties for the javafx course search screen!
    // added these to work with the table loading methods in course search screen
    private final IntegerProperty courseNumber = new SimpleIntegerProperty();
    private final StringProperty mnemonic = new SimpleStringProperty();
    private final StringProperty title = new SimpleStringProperty();
    private final DoubleProperty averageRating = new SimpleDoubleProperty();
    // Traditional fields that were already given in class example
    // keeping these because they are used in course review database
    private final int crn;
    private final String name;
    private final String mnem;
    private final double avgrating;

    // Constructors for JavaFX property using for the controller class
    public Course(String mnemonic, int courseNumber, String title, double averageRating) {
        // setting all properties for javafx
        setMnemonic(mnemonic);
        setCourseNumber(courseNumber);
        setTitle(title);
        setAverageRating(averageRating);
        // using the same thing to set others as well! (normal properties
        this.mnem = mnemonic;
        this.crn = courseNumber;
        this.name = title;
        this.avgrating = averageRating;

    }

    // Constructors for JavaFX property using for the controller class and also to initialize this class without the average rating
    public Course(String mnemonic, int courseNumber, String title) {
        // setting all properties for javafx
        setMnemonic(mnemonic);
        setCourseNumber(courseNumber);
        setTitle(title);
        //setAverageRating(averageRating);
        // using the same thing to set others as well! (normal properties
        this.mnem = mnemonic;
        this.crn = courseNumber;
        this.name = title;
        this.avgrating = 0.0;

    }

    // ALL JavaFX property accessors--------------------------------------
    // Below are all the specific accessors for the java fx properties I use in the course search screen
    // these will return the exact properties
    public StringProperty courseNumberAsStringProperty(){
        StringProperty numProp = new SimpleStringProperty();
        numProp.set("" + crn);
        return numProp;
    }
    
    public StringProperty mnemonicProperty() {
        return mnemonic;
    }

    public IntegerProperty courseNumberProperty() {
        return courseNumber;
    }

    public StringProperty titleProperty() {
        return title;
    }

    public DoubleProperty averageRatingProperty() {
        return averageRating;
    }

    // these are all the standard getters and setters for ALL the properties
    // get standard crn
    public int getCrn() {
        return crn;
    }
    // get string mnemonic
    public String getMnem() {
        return mnem;
    }
    // get string name
    public String getName() {
        return name;
    }

    // get double average rating
    public double getAvgrating() {
        return avgrating;
    }
    // get normal string from course Mnemonic
    public String getMnemonic() {
        return mnemonic.get();
    }
    // set course mnemonic for the javaFx
    public void setMnemonic(String mnemonic) {
        this.mnemonic.set(mnemonic);
    }
    // get java property as a number
    public int getCourseNumber() {
        return courseNumber.get();
    }
    // get course number java fx property
    public void setCourseNumber(int courseNumber) {
        this.courseNumber.set(courseNumber);
    }

    // get the title from the javafx property
    public String getTitle() {
        return title.get();
    }
    // set the title for the java fx
    public void setTitle(String title) {
        this.title.set(title);
    }
    // get the averageRating from the javafx
    public double getAverageRating() {
        return averageRating.get();
    }
    // set the average rating for the javafx
    public void setAverageRating(double averageRating) {
        this.averageRating.set(averageRating);
    }

    public String toString() {
        return "Course{" +
                "mnem=" + mnem + "\\" +
                "crn=" + crn + "\\" +
                "name=" + name +"\\" +
                "avgrating=" + avgrating + "\\" +
                "}";
    }
}
