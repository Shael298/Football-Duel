import javafx.scene.canvas.*;
import javafx.scene.paint.*;

public class Ball extends GameObject {

    public static final double WALL_RESTITUTION = 0.88;
    private static final double DRAG = 0.55;

    private double rotationAngle;

    public Ball(double x, double y) {
        super(x, y, 10, 1.0, Color.WHITE);
    }

    public void reset(double x, double y) {
        setPosition(x, y);
        setVelocity(0, 0);
        rotationAngle = 0;
    }

    public void addSpin(double spinAmount) {
        rotationAngle += spinAmount;
    }

    @Override
    public void update(double deltaTime) {
        // Add drag to stop the ball feeling too floaty
        getVelocity().scale(1.0 / (1.0 + (DRAG * deltaTime)));
        integrate(deltaTime);
        rotationAngle += getVelocity().length() * deltaTime * 2.8;
    }

    @Override
    public void draw(GraphicsContext graphicsContext) {
        double ballX = getX();
        double ballY = getY();
        double ballRadius = getRadius();

        graphicsContext.setFill(getFillColor());
        graphicsContext.fillOval(ballX - ballRadius, ballY - ballRadius, ballRadius * 2, ballRadius * 2);
        graphicsContext.setStroke(Color.BLACK);
        graphicsContext.setLineWidth(2);
        graphicsContext.strokeOval(ballX - ballRadius, ballY - ballRadius, ballRadius * 2, ballRadius * 2);

        graphicsContext.save();
        // the plus sign spins just enough to show motion
        graphicsContext.translate(ballX, ballY);
        graphicsContext.rotate(rotationAngle);
        graphicsContext.setStroke(Color.BLACK);
        graphicsContext.setLineWidth(2.5);
        graphicsContext.strokeLine(-ballRadius * 0.48, 0, ballRadius * 0.48, 0);
        graphicsContext.strokeLine(0, -ballRadius * 0.48, 0, ballRadius * 0.48);

        graphicsContext.restore();
    }
}
