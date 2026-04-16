import javafx.geometry.*;
import javafx.scene.canvas.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.scene.shape.*;

// one human controlled player
public class Player extends GameObject {

    private static final double ACCELERATION = 1800;
    private static final double DRAG = 7.0;
    private static final double MAX_SPEED = 320;
    private static final double KICK_COOLDOWN = 0.30;
    private static final double KICK_IMPULSE = 360;
    private static final double IMPACT_DURATION = 0.22;
    private static final double RING_GAP = 6;
    private static final double RING_LINE_WIDTH = 3;
    private static final double IMPACT_GROWTH = 28;

    private final String name;
    private final String badge;
    private final Color detailColor;
    private Vector2 facing;
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;
    private int score;
    private double kickCooldown;
    private double kickImpactTimer;


    public Player(String name, String badge, Color fillColor, Color detailColor,
                  double startX, double startY, Vector2 facing) {
        super(startX, startY, 24, 6.0, fillColor);
        this.name = name;
        this.badge = badge;
        this.detailColor = detailColor;
        this.facing = facing.copy().normalise();
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public void incrementScore() {
        score++;
    }

    public void resetScore() {
        score = 0;
    }

    public void setInput(boolean up, boolean down, boolean left, boolean right) {
        this.up = up;
        this.down = down;
        this.left = left;
        this.right = right;
    }

    public void reset(double x, double y, Vector2 newFacing) {
        setPosition(x, y);
        setVelocity(0, 0);
        facing = newFacing.copy().normalise();
        kickCooldown = 0;
    }

    public boolean tryKick(Ball ball) {
        if (kickCooldown > 0) {
            return false;
        }

        Vector2 ballOffset = ball.getPosition().copy().subtract(getPosition());
        double reach = getRadius() + ball.getRadius() + 6;

        if (ballOffset.lengthSquared() > (reach * reach)) {
            return false;
        }

        if (ballOffset.lengthSquared() == 0) {
            ballOffset = facing.copy();
        }
        else {
            ballOffset.normalise();
        }

        return finishKick(ball, ballOffset);
    }

    public boolean tryKickToward(Ball ball, Vector2 direction) {
        if (kickCooldown > 0) {
            return false;
        }

        Vector2 ballOffset = ball.getPosition().copy().subtract(getPosition());
        double reach = getRadius() + ball.getRadius() + 6;

        if (ballOffset.lengthSquared() > (reach * reach)) {
            return false;
        }

        Vector2 kickDirection = direction.copy();
        if (kickDirection.lengthSquared() == 0) {
            kickDirection = facing.copy();
        }
        else {
            kickDirection.normalise();
        }

        return finishKick(ball, kickDirection);
    }

    private boolean finishKick(Ball ball, Vector2 kickDirection) {
        Vector2 impulse = kickDirection.copy().scale(KICK_IMPULSE);
        impulse.add(getVelocity().copy().scale(0.35));
        // Some player momentum carries into the kick
        ball.getVelocity().add(impulse);
        ball.addSpin(90);

        getVelocity().subtract(kickDirection.copy().scale(20));
        kickImpactTimer = IMPACT_DURATION;
        kickCooldown = KICK_COOLDOWN;
        return true;
    }

    @Override
    public void update(double deltaTime) {
        Vector2 movementInput = new Vector2();

        if (up) {
            movementInput.add(new Vector2(0, -1));
        }
        if (down) {
            movementInput.add(new Vector2(0, 1));
        }
        if (left) {
            movementInput.add(new Vector2(-1, 0));
        }
        if (right) {
            movementInput.add(new Vector2(1, 0));
        }

        if (movementInput.lengthSquared() > 0) {
            movementInput.normalise();
            facing = movementInput.copy();
            // Facing follows the last movement direction
            getVelocity().add(movementInput.scale(ACCELERATION * deltaTime));
        }

        getVelocity().scale(1.0 / (1.0 + (DRAG * deltaTime)));
        getVelocity().limit(MAX_SPEED);
        integrate(deltaTime);

        if (kickImpactTimer > 0) {
            kickImpactTimer = Math.max(0, kickImpactTimer - deltaTime);
        }

        if (kickCooldown > 0) {
            kickCooldown = Math.max(0, kickCooldown - deltaTime);
        }
    }

    @Override
    public void draw(GraphicsContext graphicsContext) {
        double playerX = getX();
        double playerY = getY();
        double playerRadius = getRadius();

        graphicsContext.setFill(getFillColor());
        graphicsContext.fillOval(playerX - playerRadius, playerY - playerRadius, playerRadius * 2, playerRadius * 2);

        graphicsContext.setLineWidth(3);
        graphicsContext.setStroke(detailColor);
        graphicsContext.strokeOval(playerX - playerRadius, playerY - playerRadius, playerRadius * 2, playerRadius * 2);

        double ringX = playerX - playerRadius - RING_GAP;
        double ringY = playerY - playerRadius - RING_GAP;
        double ringSize = (playerRadius * 2) + (RING_GAP * 2);
        double chargeAmount = 1.0 - (kickCooldown / KICK_COOLDOWN);
        chargeAmount = Math.max(0, Math.min(1, chargeAmount));

        graphicsContext.save();
        graphicsContext.setGlobalAlpha(0.25);
        graphicsContext.setLineWidth(2);
        graphicsContext.setStroke(detailColor);
        graphicsContext.strokeOval(ringX, ringY, ringSize, ringSize);
        graphicsContext.restore();

        if (kickCooldown > 0) {
            double fade = 0.35 + (0.65 * chargeAmount);
            graphicsContext.save();
            graphicsContext.setGlobalAlpha(fade);
            graphicsContext.setLineWidth(RING_LINE_WIDTH);
            graphicsContext.setStroke(detailColor);
            graphicsContext.strokeArc(ringX, ringY, ringSize, ringSize, 90, -(360 * chargeAmount), ArcType.OPEN);
            graphicsContext.restore();
        }
        else {
            graphicsContext.setLineWidth(RING_LINE_WIDTH);
            graphicsContext.setStroke(detailColor);
            graphicsContext.strokeOval(ringX, ringY, ringSize, ringSize);
        }

        if (kickImpactTimer > 0) {
            double kickFlash = 1.0 - (kickImpactTimer / IMPACT_DURATION);
            double effectRadius = playerRadius + (kickFlash * IMPACT_GROWTH);
            double effectAlpha = 1.0 - kickFlash;

            graphicsContext.save();
            graphicsContext.setGlobalAlpha(effectAlpha);
            graphicsContext.setStroke(Color.ORANGE);
            graphicsContext.setLineWidth(2 + ((1.0 - kickFlash) * 3));
            graphicsContext.strokeOval(playerX - effectRadius, playerY - effectRadius, effectRadius * 2, effectRadius * 2);
            graphicsContext.restore();
        }

        graphicsContext.setFill(detailColor);
        graphicsContext.setFont(Font.font("Verdana", FontWeight.BOLD, 18));
        graphicsContext.setTextAlign(TextAlignment.CENTER);
        graphicsContext.setTextBaseline(VPos.CENTER);
        graphicsContext.fillText(badge, playerX, playerY + 1);
    }
}
