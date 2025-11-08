module com.udacity.catpoint.image {
    // This exports the package containing AwsImageService and FakeImageService
    exports com.udacity.catpoint.image; 

    // These are the libraries this module needs
    requires org.slf4j;
    requires software.amazon.awssdk.auth;
    requires software.amazon.awssdk.core;
    requires software.amazon.awssdk.regions;
    requires software.amazon.awssdk.services.rekognition;
    requires java.desktop; // For BufferedImage
}