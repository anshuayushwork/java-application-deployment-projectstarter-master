module com.udacity.catpoint.security {
    // Your requires statements
    requires com.udacity.catpoint.image;
    requires com.google.gson;
    requires com.google.common;
    requires com.miglayout.swing;
    requires org.slf4j;
    requires java.desktop;
    requires java.prefs;

    // This is the single, combined line
    opens com.udacity.catpoint.data to com.google.gson, org.mockito.core;
}