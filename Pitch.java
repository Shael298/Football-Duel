import javafx.scene.canvas.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;

// draws the pitch and decides when a goal counts
public class Pitch {

    public static final int NO_GOAL = 0;
    public static final int LEFT_GOAL = 1;
    public static final int RIGHT_GOAL = 2;

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final double goalDepth;
    private final double goalHeight;
    private static final double CENTRE_CIRCLE_RADIUS = 75;
    private static final double CENTRE_SPOT_RADIUS = 5;
    private static final double PENALTY_BOX_WIDTH = 120;
    private static final double PENALTY_BOX_HEIGHT = 220;
    private static final double CORNER_ARC_RADIUS = 16;
    private static final double PENALTY_ARC_RADIUS = 60;
    private static final double PENALTY_SPOT_OFFSET = 80;


    public Pitch(double x, double y, double width, double height,
                 double goalDepth, double goalHeight) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.goalDepth = goalDepth;
        this.goalHeight = goalHeight;
    }

    public double getCenterX() {
        return x + (width / 2.0);
    }

    public double getLeft() {
        return x;
    }

    public double getRight() {
        return x + width;
    }

    public double getTop() {
        return y;
    }

    public double getBottom() {
        return y + height;
    }

    public double getCenterY() {
        return y + (height / 2.0);
    }

    public double getLeftKickoffX() {
        return x + (width * 0.25);
    }

    public double getRightKickoffX() {
        return x + (width * 0.75);
    }

    public double getGoalTop() {
        return y + ((height - goalHeight) / 2.0);
    }

    public double getGoalBottom() {
        return getGoalTop() + goalHeight;
    }

    private boolean isInGoal(double ballCentreY, double ballRadius) {
        // if the ball goes through the open bit it should count
        return ballCentreY > (getGoalTop() + (ballRadius * 0.30))
            && ballCentreY < (getGoalBottom() - (ballRadius * 0.30));
    }

    public int checkGoal(Ball ball) {
        if (!isInGoal(ball.getY(), ball.getRadius())) {
            return NO_GOAL;
        }

        if ((ball.getX() + ball.getRadius()) < x) {
            return LEFT_GOAL;
        }

        if ((ball.getX() - ball.getRadius()) > (x + width)) {
            return RIGHT_GOAL;
        }

        return NO_GOAL;
    }

    public void confinePlayer(Player player) {
        // if the player drifts out we just nudge them back in
        double confinedX = Math.max(x + player.getRadius(),
            Math.min(x + width - player.getRadius(), player.getX()));
        double confinedY = Math.max(y + player.getRadius(),
            Math.min(y + height - player.getRadius(), player.getY()));

        player.setPosition(confinedX, confinedY);
    }

    public void bounceBall(Ball ball) {
        double ballRadius = ball.getRadius();
        Vector2 ballVelocity = ball.getVelocity();
        boolean inGoal = isInGoal(ball.getY(), ballRadius);

        // top and bottom walls always bounce
        if ((ball.getY() - ballRadius) <= y) {
            ball.setPosition(ball.getX(), y + ballRadius);
            ballVelocity.set(ballVelocity.getX(), Math.abs(ballVelocity.getY()) * Ball.WALL_RESTITUTION);
        }

        if ((ball.getY() + ballRadius) >= (y + height)) {
            ball.setPosition(ball.getX(), (y + height) - ballRadius);
            ballVelocity.set(ballVelocity.getX(), -Math.abs(ballVelocity.getY()) * Ball.WALL_RESTITUTION);
        }

        // if the ball is in the open goal area we let it pass instead of bounce
        if (!inGoal && ((ball.getX() - ballRadius) <= x)) {
            ball.setPosition(x + ballRadius, ball.getY());
            ballVelocity.set(Math.abs(ballVelocity.getX()) * Ball.WALL_RESTITUTION, ballVelocity.getY());
        }

        if (!inGoal && ((ball.getX() + ballRadius) >= (x + width))) {
            ball.setPosition((x + width) - ballRadius, ball.getY());
            ballVelocity.set(-Math.abs(ballVelocity.getX()) * Ball.WALL_RESTITUTION, ballVelocity.getY());
        }
    }

    public void draw(GraphicsContext graphicsContext) {
        graphicsContext.setFill(Color.rgb(0, 184, 61));
        graphicsContext.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        graphicsContext.setFill(Color.rgb(0, 200, 70));
        graphicsContext.fillRect(x, y, width, height);

        graphicsContext.setLineWidth(4);
        graphicsContext.setStroke(Color.WHITE);
        graphicsContext.strokeRect(x, y, width, height);

        graphicsContext.strokeLine(getCenterX(), y, getCenterX(), y + height);
        graphicsContext.strokeOval(getCenterX() - CENTRE_CIRCLE_RADIUS, getCenterY() - CENTRE_CIRCLE_RADIUS,
            CENTRE_CIRCLE_RADIUS * 2, CENTRE_CIRCLE_RADIUS * 2);
        graphicsContext.fillOval(getCenterX() - CENTRE_SPOT_RADIUS, getCenterY() - CENTRE_SPOT_RADIUS,
            CENTRE_SPOT_RADIUS * 2, CENTRE_SPOT_RADIUS * 2);

        double penaltyBoxTop = y + ((height - PENALTY_BOX_HEIGHT) / 2.0);
        graphicsContext.strokeRect(x, penaltyBoxTop, PENALTY_BOX_WIDTH, PENALTY_BOX_HEIGHT);
        graphicsContext.strokeRect(x + width - PENALTY_BOX_WIDTH, penaltyBoxTop, PENALTY_BOX_WIDTH, PENALTY_BOX_HEIGHT);

        graphicsContext.setStroke(Color.WHITE);
        graphicsContext.setLineWidth(3);
        graphicsContext.strokeRect(x - goalDepth, getGoalTop(), goalDepth, goalHeight);
        graphicsContext.strokeRect(x + width, getGoalTop(), goalDepth, goalHeight);

        graphicsContext.strokeArc(x - CORNER_ARC_RADIUS, y - CORNER_ARC_RADIUS,
            CORNER_ARC_RADIUS * 2, CORNER_ARC_RADIUS * 2, 270, 90, ArcType.OPEN);
        graphicsContext.strokeArc(x + width - CORNER_ARC_RADIUS, y - CORNER_ARC_RADIUS,
            CORNER_ARC_RADIUS * 2, CORNER_ARC_RADIUS * 2, 180, 90, ArcType.OPEN);
        graphicsContext.strokeArc(x - CORNER_ARC_RADIUS, y + height - CORNER_ARC_RADIUS,
            CORNER_ARC_RADIUS * 2, CORNER_ARC_RADIUS * 2, 0, 90, ArcType.OPEN);
        graphicsContext.strokeArc(x + width - CORNER_ARC_RADIUS, y + height - CORNER_ARC_RADIUS,
            CORNER_ARC_RADIUS * 2, CORNER_ARC_RADIUS * 2, 90, 90, ArcType.OPEN);

        double leftPenaltySpotX = x + PENALTY_SPOT_OFFSET;
        double rightPenaltySpotX = x + width - PENALTY_SPOT_OFFSET;
        graphicsContext.strokeArc(leftPenaltySpotX - PENALTY_ARC_RADIUS, getCenterY() - PENALTY_ARC_RADIUS,
            PENALTY_ARC_RADIUS * 2, PENALTY_ARC_RADIUS * 2, 312, 96, ArcType.OPEN);
        graphicsContext.strokeArc(rightPenaltySpotX - PENALTY_ARC_RADIUS, getCenterY() - PENALTY_ARC_RADIUS,
            PENALTY_ARC_RADIUS * 2, PENALTY_ARC_RADIUS * 2, 132, 96, ArcType.OPEN);
    }
}
