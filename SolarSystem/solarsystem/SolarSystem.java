package solarsystem;

import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.image.Image;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import javafx.scene.image.ImageView;
import javafx.scene.transform.Translate;

public class SolarSystem extends Application {

    private static final int WIDTH = 1150; // The width of window
    private static final int HEIGHT = 800; // The height ofwindow

    private double mouse0, mouse1; // Variables to track mouse position for rotation
    private double angle0 = 0; // Rotation angle for the X-axis
    private double angle1 = 0; // Rotation angle for the Y-axis

    @Override
    public void start(Stage primaryStage) {
        // Setting up materials for the solar system (Sun and planets)
        PhongMaterial sunMaterial = new PhongMaterial();
        sunMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/img/Sun.jpg"))); // Sun texture
        sunMaterial.setSpecularColor(Color.YELLOW); // Add shine to the Sun

        // Setting up materials for the planets
        PhongMaterial mercuryMaterial = new PhongMaterial();
        mercuryMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/img/Mercury.jpg")));

        PhongMaterial venusMaterial = new PhongMaterial();
        venusMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/img/Venus.jpg")));

        PhongMaterial earthMaterial = new PhongMaterial();
        earthMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/img/EarthTextureMap.jpg")));
        earthMaterial.setSpecularMap(new Image(getClass().getResourceAsStream("/img/EarthSpecularMap.jpg"))); // Add shine to Earth
        earthMaterial.setBumpMap(new Image(getClass().getResourceAsStream("/img/EarthBumpMap.jpg")));
        PhongMaterial marsMaterial = new PhongMaterial();
        marsMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/img/Mars.jpg")));

        PhongMaterial jupiterMaterial = new PhongMaterial();
        jupiterMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/img/Jupiter.jpg")));

        // Create the Sun
        Sphere sun = new Sphere(50); 
        sun.setMaterial(sunMaterial); 

        // Create planets using the createPlanet method
        Group mercury = createPlanet(10, mercuryMaterial, 100, "Mercury"); 
        Group venus = createPlanet(15, venusMaterial, 130, "Venus"); 
        Group earth = createPlanet(20, earthMaterial, 170, "Earth"); 
        Group mars = createPlanet(15, marsMaterial, 220, "Mars"); 
        Group jupiter = createPlanet(35, jupiterMaterial, 300, "Jupiter"); 

        // Group Sun and planets 
        Group solarSystem = new Group();
        solarSystem.getChildren().addAll(sun, mercury, venus, earth, mars, jupiter);
//        // Add a PointLight to simulate the Sun's light
//        PointLight pointLight = new PointLight();
//        pointLight.setColor(Color.YELLOW); // Sun-like color
//        pointLight.setTranslateX(0); // Position at the center (Sun's position)
//        pointLight.setTranslateY(0);
//        pointLight.setTranslateZ(0);
//
//       // Add the light to the solar system group
//       solarSystem.getChildren().add(pointLight);

        //The background image (galaxy)
        Image image = new Image(getClass().getResourceAsStream("/img/Galaxy.jpg"));
        ImageView galaxy = new ImageView(image);
        galaxy.getTransforms().add(new Translate(-image.getWidth() / 2, -image.getHeight() / 2, 800)); // Position the background

        // Group solar system and background
        Group space = new Group();
        space.getChildren().addAll(solarSystem, galaxy);

        // Set up the scene and camera
        Scene scene = new Scene(space, WIDTH, HEIGHT, true, SceneAntialiasing.BALANCED);
        Camera camera = new PerspectiveCamera(true); // Enable a perspective 3D camera
        camera.setNearClip(1); 
        camera.setFarClip(2000); 
        camera.setTranslateZ(-500); 
        scene.setCamera(camera);

        // Add controls for zooming and rotating
        addScrollZoom(scene, solarSystem); 
        addMouseRotation(scene, solarSystem); 

        // Add animations for the Sun and planetary orbits
        AnimationTimer timer = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (lastUpdate > 0) {
                    double delta = (now - lastUpdate) / 1e9; // Time in seconds since last update
                    // Rotate the Sun around its axis
                    sun.setRotationAxis(Rotate.Y_AXIS); // Rotate around Y-axis
                    sun.setRotate(sun.getRotate() + 30 * delta); // Rotation speed

                    // Orbit the planets around the Sun
                    orbitPlanet(mercury, delta, 15); 
                    orbitPlanet(venus, delta, 12); 
                    orbitPlanet(earth, delta, 10); 
                    orbitPlanet(mars, delta, 8); 
                    orbitPlanet(jupiter, delta, 5); 
                }
                lastUpdate = now;
            }
        };
        timer.start(); // Start the animation

        // Set up a scene
        primaryStage.setTitle("Solar System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Method to create planets
    private Group createPlanet(double radius, PhongMaterial material, double distanceFromSun, String name) {
        Sphere planet = new Sphere(radius); // Create a sphere for the planet
        planet.setMaterial(material); 
        planet.setTranslateX(distanceFromSun); // Position the planet at a distance from the Sun

        // Add a mouse click event for the planet
        planet.setOnMouseClicked(event -> {
            System.out.println("Selected planet: " + name); // Display the selected planet name in the console
            planet.setScaleX(1.5); // Temporarily enlarge the planet
            planet.setScaleY(1.5);
            planet.setScaleZ(1.5);

            // Reset the planet's size after 1 second
            new AnimationTimer() {
                private long start = 0;

                @Override
                public void handle(long now) {
                    if (start == 0) {
                        start = now;
                    }
                    if (now - start > 1_000_000_000) { // after 1 second
                        planet.setScaleX(1);
                        planet.setScaleY(1);
                        planet.setScaleZ(1);
                        stop(); // Stop the timer
                    }
                }
            }.start();
        });

        Group planetGroup = new Group();
        planetGroup.getChildren().add(planet);

        return planetGroup;
    }

    // Method to orbit planets around the Sun
    private void orbitPlanet(Group group, double delta, double speed) {
        Rotate rotate = new Rotate(speed * delta, Rotate.Y_AXIS); // Rotate around the Y-axis
        group.getTransforms().add(rotate);
    }

    // Scroll zoom control
    private void addScrollZoom(Scene scene, Node node) {
        scene.setOnScroll((ScrollEvent event) -> {
            double delta = event.getDeltaY() * 0.1; // Zoom increment
            node.setTranslateZ(node.getTranslateZ() + delta); 
        });
    }

    // Mouse rotation controls
    private void addMouseRotation(Scene scene, Node node) {
        scene.setOnMousePressed(event -> {
            mouse0 = event.getSceneX(); 
            mouse1 = event.getSceneY(); 
        });
        scene.setOnMouseDragged(event -> {
            angle0 += (event.getSceneY() - mouse1);
            angle1 += (event.getSceneX() - mouse0); 
            node.getTransforms().setAll(
                    new Rotate(angle0, Rotate.X_AXIS),
                    new Rotate(angle1, Rotate.Y_AXIS)); // Apply the rotations
            mouse0 = event.getSceneX(); 
            mouse1 = event.getSceneY(); 
        });
    }

    public static void main(String[] args) {
        System.out.println("Instructions: "
                + "\n"
                + "Click and drag to rotate the scene."
                + "\n"
                + "Scroll to zoom in/out."
                + "\n"
                + "Click on a planet to select it.");
        launch(args);
    }
}
