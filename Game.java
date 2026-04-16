import java.util.*;
import javafx.animation.*;
import javafx.application.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.stage.*;
import javafx.util.*;

// main game class with the ui and game loop
public class Game extends Application {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 600;

    private static final int WIN_SCORE = 5;
    private static final int TWO_PLAYER = 0;
    private static final int EASY_AI = 1;
    private static final int HARD_AI = 2;
    private static final String TITLE = "Football Duel";
    private static final String AUTHORS = "Shael Kumar and 3 other developers";
    private static final double GOAL_POP_TIME = 0.22;
    private static final double GOAL_HOLD_TIME = 0.55;
    private static final double GOAL_FADE_TIME = 0.45;
    private static final double WINNER_POP_TIME = 0.32;
    private static final double ANNOUNCEMENT_START_SCALE = 0.78;

    private final Pitch pitch = new Pitch(70, 50, 820, 500, 32, 190);
    private final Player playerOne = new Player("Player 1", "1",
        Color.rgb(240, 99, 69), Color.WHITE, pitch.getLeftKickoffX(), pitch.getCenterY(), new Vector2(1, 0));
    private final Player playerTwo = new Player("Player 2", "2",
        Color.rgb(52, 152, 219), Color.WHITE, pitch.getRightKickoffX(), pitch.getCenterY(), new Vector2(-1, 0));
    private final Ball ball = new Ball(pitch.getCenterX(), pitch.getCenterY());
    private final AIController aiController = new AIController(playerTwo, ball, pitch);
    private final ArrayList<GameObject> gameObjects = new ArrayList<>();
    private final ArrayList<KeyCode> activeKeys = new ArrayList<>();

    private GraphicsContext gc;
    private Label playerOneNameLabel;
    private Label playerTwoNameLabel;
    private Label playerOneScoreLabel;
    private Label playerTwoScoreLabel;
    private Label hudTitleLabel;
    private Label hudSubtitleLabel;
    private Label hudModeLabel;
    private Label controlsLabel;
    private Label announcementLabel;
    private VBox mainMenuPane;
    private Animation announcementAnimation;
    private AnimationTimer animationTimer;
    private int matchMode = TWO_PLAYER;
    private boolean matchOver;
    private boolean mainMenuVisible = true;
    private boolean firstFrame = true;
    private double kickoffPause;
    private long previousFrame;

    public Game() {
        gameObjects.add(playerOne);
        gameObjects.add(playerTwo);
        gameObjects.add(ball);
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        gc = canvas.getGraphicsContext2D();

        playerOneNameLabel = new Label("Player 1");
        playerTwoNameLabel = new Label("Player 2");
        playerOneScoreLabel = new Label("0");
        playerTwoScoreLabel = new Label("0");
        hudTitleLabel = new Label(TITLE);
        hudTitleLabel.setTextFill(Color.YELLOW);
        hudTitleLabel.setAlignment(Pos.CENTER);
        hudTitleLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        hudSubtitleLabel = new Label("First to 5 goals wins");
        hudSubtitleLabel.setTextFill(Color.YELLOW);
        hudSubtitleLabel.setAlignment(Pos.CENTER);
        hudSubtitleLabel.setStyle("-fx-font-size: 16px;");

        hudModeLabel = new Label("Mode: 2 Player");
        hudModeLabel.setTextFill(Color.WHITE);
        hudModeLabel.setAlignment(Pos.CENTER);
        hudModeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        playerOneNameLabel.setTextFill(Color.RED);
        playerTwoNameLabel.setTextFill(Color.CYAN);
        playerOneNameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        playerTwoNameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        playerOneScoreLabel.setTextFill(Color.RED);
        playerTwoScoreLabel.setTextFill(Color.CYAN);
        playerOneScoreLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        playerTwoScoreLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        VBox middleHud = new VBox(0, hudTitleLabel, hudSubtitleLabel, hudModeLabel);
        middleHud.setAlignment(Pos.CENTER);

        VBox leftHud = new VBox(0, playerOneNameLabel, playerOneScoreLabel);
        leftHud.setAlignment(Pos.CENTER_LEFT);
        VBox rightHud = new VBox(0, playerTwoNameLabel, playerTwoScoreLabel);
        rightHud.setAlignment(Pos.CENTER_RIGHT);

        BorderPane topScoreBar = new BorderPane();
        topScoreBar.setLeft(leftHud);
        topScoreBar.setCenter(middleHud);
        topScoreBar.setRight(rightHud);
        topScoreBar.setPrefHeight(78);
        topScoreBar.setStyle("-fx-background-color: #0033aa; -fx-padding: 8 52 8 52;");

        controlsLabel = new Label();
        controlsLabel.setTextFill(Color.WHITE);
        controlsLabel.setAlignment(Pos.CENTER);
        controlsLabel.setMaxWidth(Double.MAX_VALUE);
        controlsLabel.setStyle("-fx-background-color: #008833; -fx-padding: 10;");

        announcementLabel = new Label();
        announcementLabel.setTextFill(Color.WHITE);
        announcementLabel.setVisible(false);
        announcementLabel.setMouseTransparent(true);
        announcementLabel.setAlignment(Pos.CENTER);
        // just for the popup look
        announcementLabel.setStyle(
            "-fx-background-color: rgba(0, 50, 150, 1.0);" +
            "-fx-border-color: white;" +
            "-fx-border-width: 3;" +
            "-fx-padding: 20 20 20 25;" +
            "-fx-background-radius: 0;" +
            "-fx-border-radius: 0;");

        mainMenuPane = createMainMenu();

        StackPane gamePane = new StackPane(canvas, announcementLabel, mainMenuPane);
        gamePane.setStyle("-fx-background-color: #66aaff; -fx-padding: 10;");
        gamePane.setOnMouseClicked(event -> gamePane.requestFocus());

        MenuBar menuBar = createMenuBar();

        VBox topBox = new VBox(menuBar, topScoreBar);
        BorderPane mainPane = new BorderPane();
        mainPane.setTop(topBox);
        mainPane.setCenter(gamePane);
        mainPane.setBottom(controlsLabel);
        mainPane.setStyle("-fx-background-color: #66aaff;");
        mainPane.setFocusTraversable(true);

        Scene scene = new Scene(mainPane, WIDTH + 24, HEIGHT + 190);
        scene.setOnKeyPressed(this::handleKeyPressed);
        scene.setOnKeyReleased(this::handleKeyReleased);

        stage.setTitle(TITLE);
        stage.setScene(scene);
        stage.show();

        showMainMenu();
        mainPane.requestFocus();

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (firstFrame) {
                    firstFrame = false;
                    previousFrame = now;
                    draw();
                    return;
                }

                // convert dt from nanoseconds to seconds
                double deltaTime = (now - previousFrame) / 1000000000.0;
                previousFrame = now;

                update(deltaTime);
                draw();
            }
        };

        animationTimer.start();
    }

    private MenuBar createMenuBar() {
        MenuItem mainMenuItem = new MenuItem("Main Menu");
        mainMenuItem.setOnAction(event -> showMainMenu());

        MenuItem restartItem = new MenuItem("Restart Match");
        restartItem.setOnAction(event -> restartMatch());

        MenuItem quitItem = new MenuItem("Quit");
        quitItem.setOnAction(event -> Platform.exit());

        Menu fileMenu = new Menu("File");
        fileMenu.getItems().add(mainMenuItem);
        fileMenu.getItems().add(restartItem);
        fileMenu.getItems().add(quitItem);

        MenuItem twoPlayerItem = new MenuItem("2 Player");
        twoPlayerItem.setOnAction(event -> setMatchMode(TWO_PLAYER));

        MenuItem easyAIItem = new MenuItem("Easy AI");
        easyAIItem.setOnAction(event -> setMatchMode(EASY_AI));

        MenuItem hardAIItem = new MenuItem("Hard AI");
        hardAIItem.setOnAction(event -> setMatchMode(HARD_AI));

        Menu modeMenu = new Menu("Mode");
        modeMenu.getItems().add(twoPlayerItem);
        modeMenu.getItems().add(easyAIItem);
        modeMenu.getItems().add(hardAIItem);

        MenuItem controlsItem = new MenuItem("Controls");
        controlsItem.setOnAction(event -> showControlsDialog());

        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(event -> showAboutDialog());

        Menu helpMenu = new Menu("Help");
        helpMenu.getItems().add(controlsItem);
        helpMenu.getItems().add(aboutItem);

        MenuBar menuBar = new MenuBar();
        menuBar.getMenus().add(fileMenu);
        menuBar.getMenus().add(modeMenu);
        menuBar.getMenus().add(helpMenu);
        return menuBar;
    }

    private VBox createMainMenu() {
        Label titleLabel = new Label(TITLE);
        titleLabel.setTextFill(Color.YELLOW);
        titleLabel.setAlignment(Pos.CENTER);

        Label subtitleLabel = new Label("choose a mode to start");
        subtitleLabel.setTextFill(Color.WHITE);
        subtitleLabel.setAlignment(Pos.CENTER);

        Button twoPlayerButton = createMainMenuButton("2 Player");
        twoPlayerButton.setOnAction(event -> startMatch(TWO_PLAYER));

        Button easyAIButton = createMainMenuButton("Easy AI");
        easyAIButton.setOnAction(event -> startMatch(EASY_AI));

        Button hardAIButton = createMainMenuButton("Hard AI");
        hardAIButton.setOnAction(event -> startMatch(HARD_AI));

        Label controlsInfoLabel = new Label("player 1 uses wasd and space\nplayer 2 uses arrow keys and enter");
        controlsInfoLabel.setTextFill(Color.WHITE);
        controlsInfoLabel.setAlignment(Pos.CENTER);

        VBox menuPanel = new VBox(14, titleLabel, subtitleLabel, twoPlayerButton, easyAIButton, hardAIButton, controlsInfoLabel);
        menuPanel.setAlignment(Pos.CENTER);
        menuPanel.setMaxWidth(360);
        menuPanel.setStyle(
            "-fx-background-color: rgba(0, 50, 150, 1.0);" +
            "-fx-border-color: white;" +
            "-fx-border-width: 3;" +
            "-fx-padding: 24;");

        return menuPanel;
    }

    private Button createMainMenuButton(String text) {
        Button button = new Button(text);
        button.setTextFill(Color.WHITE);
        button.setPrefWidth(220);
        button.setStyle(
            "-fx-background-color: #008833;" +
            "-fx-border-color: white;" +
            "-fx-border-width: 2;");
        return button;
    }

    private void showControlsDialog() {
        Alert box = new Alert(Alert.AlertType.INFORMATION);
        box.setTitle("Controls");
        box.setHeaderText(TITLE + " Controls");
        box.setContentText("Player 1 moves with WASD and kicks with Space.\nIn 2 player mode player 2 moves with the arrow keys and kicks with enter.\nUse the Mode menu to switch to easy AI or hard AI.\n\nFirst player to score 5 goals wins the match.");
        box.showAndWait();
    }

    private void showAboutDialog() {
        Alert box = new Alert(Alert.AlertType.INFORMATION);
        box.setTitle("About");
        box.setHeaderText(TITLE);
        box.setContentText("Authors: " + AUTHORS + "\n\nA football game built with JavaFX vector graphics.\nPlay in 2 player mode or against easy/hard AI.\nUse the menu to restart or quit the match or go back to the main menu.");
        box.showAndWait();
    }

    private void handleKeyPressed(KeyEvent event) {
        KeyCode key = event.getCode();
        if (!activeKeys.contains(key)) {
            activeKeys.add(key);
        }

        if (mainMenuVisible) {
            return;
        }

        if (key == KeyCode.SPACE && !matchOver && kickoffPause <= 0) {
            playerOne.tryKick(ball);
        }

        if (key == KeyCode.ENTER && !isAIMode() && !matchOver && kickoffPause <= 0) {
            playerTwo.tryKick(ball);
        }

        if (key == KeyCode.R) {
            restartMatch();
        }
    }

    private void handleKeyReleased(KeyEvent event) {
        activeKeys.remove(event.getCode());
    }

    private void update(double deltaTime) {
        if (mainMenuVisible) {
            playerOne.setInput(false, false, false, false);
            playerTwo.setInput(false, false, false, false);
            return;
        }

        syncInput(deltaTime);

        if (matchOver) {
            playerOne.setInput(false, false, false, false);
            playerTwo.setInput(false, false, false, false);
            return;
        }

        if (kickoffPause > 0) {
            kickoffPause -= deltaTime;
            return;
        }

        for (GameObject gameObject : gameObjects) {
            gameObject.update(deltaTime);
        }

        CollisionMath.resolveCircleCollision(playerOne, playerTwo, 0.82);
        CollisionMath.resolveCircleCollision(playerOne, ball, 0.08);
        CollisionMath.resolveCircleCollision(playerTwo, ball, 0.08);

        pitch.confinePlayer(playerOne);
        pitch.confinePlayer(playerTwo);
        pitch.bounceBall(ball);

        int goal = pitch.checkGoal(ball);
        if (goal != Pitch.NO_GOAL) {
            awardGoal(goal);
        }
    }

    private void syncInput(double deltaTime) {
        playerOne.setInput(activeKeys.contains(KeyCode.W), activeKeys.contains(KeyCode.S), activeKeys.contains(KeyCode.A), activeKeys.contains(KeyCode.D));

        if (isAIMode()) {
            aiController.update(deltaTime, matchMode == HARD_AI, matchOver, kickoffPause);
        }
        else {
            playerTwo.setInput(activeKeys.contains(KeyCode.UP), activeKeys.contains(KeyCode.DOWN), activeKeys.contains(KeyCode.LEFT), activeKeys.contains(KeyCode.RIGHT));
        }
    }

    private boolean isAIMode() {
        return matchMode != TWO_PLAYER;
    }

    private void setMatchMode(int modePicked) {
        matchMode = modePicked;
        aiController.reset();
        updateControlsLabel();
        restartMatch();
    }

    private void startMatch(int modePicked) {
        mainMenuVisible = false;
        mainMenuPane.setVisible(false);
        mainMenuPane.setManaged(false);
        setMatchMode(modePicked);
        mainMenuPane.getScene().getRoot().requestFocus();
    }

    private void showMainMenu() {
        mainMenuVisible = true;
        activeKeys.clear();
        playerOne.resetScore();
        playerTwo.resetScore();
        playerOne.setInput(false, false, false, false);
        playerTwo.setInput(false, false, false, false);
        playerOne.stop();
        playerTwo.stop();
        ball.stop();
        matchOver = false;
        kickoffPause = 0;
        aiController.reset();
        resetPositions();
        hideAnnouncement();
        firstFrame = true;
        updateHud();
        controlsLabel.setText("choose a mode to start the match");
        mainMenuPane.setVisible(true);
        mainMenuPane.setManaged(true);
    }

    private void awardGoal(int goalHit) {
        Player scorer;

        if (goalHit == Pitch.LEFT_GOAL) {
            scorer = playerTwo;
        }
        else {
            scorer = playerOne;
        }

        scorer.incrementScore();
        updateHud();

        if (scorer.getScore() >= WIN_SCORE) {
            matchOver = true;
            kickoffPause = 0;
            playerOne.stop();
            playerTwo.stop();
            ball.stop();
            showWinnerAnnouncement(scorer);
            return;
        }

        resetPositions();
        kickoffPause = 1.1;
        showGoalAnnouncement(scorer);
    }

    private void restartMatch() {
        playerOne.resetScore();
        playerTwo.resetScore();
        matchOver = false;
        kickoffPause = 1.0;
        aiController.reset();
        activeKeys.clear();
        resetPositions();
        hideAnnouncement();
        updateControlsLabel();
        updateHud();
        firstFrame = true;
    }

    private void resetPositions() {
        playerOne.reset(pitch.getLeftKickoffX(), pitch.getCenterY(), new Vector2(1, 0));
        playerTwo.reset(pitch.getRightKickoffX(), pitch.getCenterY(), new Vector2(-1, 0));
        ball.reset(pitch.getCenterX(), pitch.getCenterY());
    }

    private void updateHud() {
        playerOneScoreLabel.setText(String.valueOf(playerOne.getScore()));
        playerTwoScoreLabel.setText(String.valueOf(playerTwo.getScore()));
        hudSubtitleLabel.setText(matchOver ? "Match complete" : "First to 5 goals wins");
        hudModeLabel.setText("Mode: " + getMatchModeLabel());
    }

    private void updateControlsLabel() {
        if (isAIMode()) {
            controlsLabel.setText("Player 1: WASD + Space    Opponent: " + getMatchModeLabel() + "    R: Restart Match");
        }
        else {
            controlsLabel.setText("Player 1: WASD + Space    Player 2: Arrow Keys + Enter    R: Restart Match");
        }
    }

    private String getMatchModeLabel() {
        if (matchMode == EASY_AI) {
            return "Easy AI";
        }

        if (matchMode == HARD_AI) {
            return "Hard AI";
        }

        return "2 Player";
    }

    private void showGoalAnnouncement(Player scorer) {
        if (announcementAnimation != null) announcementAnimation.stop();

        announcementLabel.setText(scorer.getName() + " SCORES\nKick off resumes in a moment");
        announcementLabel.setTextFill(Color.GOLD);
        announcementLabel.setOpacity(1.0);
        announcementLabel.setScaleX(ANNOUNCEMENT_START_SCALE);
        announcementLabel.setScaleY(ANNOUNCEMENT_START_SCALE);
        announcementLabel.setVisible(true);

        ScaleTransition popIn = new ScaleTransition(Duration.seconds(GOAL_POP_TIME), announcementLabel);
        popIn.setFromX(ANNOUNCEMENT_START_SCALE);
        popIn.setFromY(ANNOUNCEMENT_START_SCALE);
        popIn.setToX(1.0);
        popIn.setToY(1.0);

        PauseTransition hold = new PauseTransition(Duration.seconds(GOAL_HOLD_TIME));

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(GOAL_FADE_TIME), announcementLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        SequentialTransition goalAnim = new SequentialTransition(popIn, hold, fadeOut);
        goalAnim.setOnFinished(event -> hideAnnouncement());
        announcementAnimation = goalAnim;
        announcementAnimation.playFromStart();
    }

    private void showWinnerAnnouncement(Player winner) {
        if (announcementAnimation != null) announcementAnimation.stop();

        announcementLabel.setText(winner.getName() + " WINS!\nPress R or use File then Restart Match");
        announcementLabel.setTextFill(winner.getFillColor());
        announcementLabel.setOpacity(1.0);
        announcementLabel.setScaleX(ANNOUNCEMENT_START_SCALE);
        announcementLabel.setScaleY(ANNOUNCEMENT_START_SCALE);
        announcementLabel.setVisible(true);

        ScaleTransition pop = new ScaleTransition(Duration.seconds(WINNER_POP_TIME), announcementLabel);
        pop.setFromX(ANNOUNCEMENT_START_SCALE);
        pop.setFromY(ANNOUNCEMENT_START_SCALE);
        pop.setToX(1.0);
        pop.setToY(1.0);
        announcementAnimation = pop;
        announcementAnimation.playFromStart();
    }

    private void hideAnnouncement() {
        if (announcementAnimation != null) announcementAnimation.stop();

        announcementLabel.setVisible(false);
        announcementLabel.setOpacity(1.0);
        announcementLabel.setScaleX(1.0);
        announcementLabel.setScaleY(1.0);
    }

    private void draw() {
        pitch.draw(gc);

        for (GameObject gameObject : gameObjects) {
            gameObject.draw(gc);
        }
    }
}
