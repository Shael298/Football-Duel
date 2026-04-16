public class AIController {
    private static final double EASY_RETHINK_TIME = 0.2;
    private static final double HARD_RETHINK_TIME = 0.1;
    private static final double EASY_KICK_ROOM = 20;
    private static final double HARD_KICK_ROOM = 30;

    private final Player bot;
    private final Ball ball;
    private final Pitch pitch;

    private double brainTimer;
    private Vector2 moveSpot = new Vector2();
    private Vector2 kickDir = new Vector2(-1, 0);

    public AIController(Player bot, Ball ball, Pitch pitch) {
        this.bot = bot;
        this.ball = ball;
        this.pitch = pitch;
    }

    public void reset() {
        brainTimer = 0;
        moveSpot = new Vector2();
        kickDir = new Vector2(-1, 0);
    }

    public void update(double deltaTime, boolean hardMode, boolean matchOver, double kickoffPause) {
        if (matchOver || kickoffPause > 0) {
            bot.setInput(false, false, false, false);
            return;
        }

        brainTimer -= deltaTime;

        if (brainTimer <= 0) {
            brainTimer = hardMode ? HARD_RETHINK_TIME : EASY_RETHINK_TIME;

            Vector2 wallKick = getWallKickDirection();
            double xGuess;
            double yGuess;
            // if the bot still looks silly later this bit is worth another go

            if (hardMode) {
                // Hard mode aims more towards the goal rather than just clearing.
                double yLead = ball.getY() + (ball.getVelocity().getY() * 0.2);
                kickDir = new Vector2((pitch.getLeft() - 20) - ball.getX(), pitch.getCenterY() - yLead).normalise();
            }
            else {
                // Easy mode mostly just kicks back toward the left side
                kickDir = new Vector2(-1, (pitch.getCenterY() - ball.getY()) * 0.01).normalise();
            }

            // Handle ball getting close to the wall.
            if (wallKick != null) {
                // First pick a bounce direction, then stand a bit off the ball so the kick can actually happen
                double sideBack = hardMode ? 70 : 50;
                double upDown = hardMode ? 50 : 30;
                double topBit = pitch.getTop() + 70;
                double bottomBit = pitch.getBottom() - 70;

                kickDir = wallKick;
                xGuess = ball.getX() - sideBack;
                yGuess = ball.getY();

                if (wallKick.getX() > 0) {
                    // Bank it first then come back in with the bot needing to sit slightly above or below the ball here.
                    if (wallKick.getY() > 0) {
                        yGuess = ball.getY() + upDown;
                    }
                    else {
                        yGuess = ball.getY() - upDown;
                    }
                }
                else if (ball.getY() <= topBit) {
                    yGuess = ball.getY() + upDown;
                }
                else if (ball.getY() >= bottomBit) {
                    yGuess = ball.getY() - upDown;
                }
                else if (Math.abs(bot.getY() - ball.getY()) < 20) {
                    // If the bot is too level with the ball it just moves it nowhere useful.
                    if (bot.getY() <= ball.getY()) {
                        yGuess = ball.getY() + upDown;
                    }
                    else {
                        yGuess = ball.getY() - upDown;
                    }
                }

                moveSpot = keepInside(new Vector2(xGuess, yGuess));
            }
            else if (ball.getX() > (pitch.getCenterX() + 20) && ball.getVelocity().getX() > 40) {
                // Bot tries to get goal side instead of just following behind it
                double lookBit = 0.2;
                double sideBit = hardMode ? 40 : 30;
                double xLook = ball.getX() + (ball.getVelocity().getX() * lookBit);
                double yLook = ball.getY() + (ball.getVelocity().getY() * lookBit);

                xGuess = Math.max(ball.getX() + sideBit, xLook + sideBit);
                yGuess = yLook;

                if (ball.getY() < pitch.getCenterY()) {
                    yGuess += 20;
                }
                else {
                    yGuess -= 20;
                }

                moveSpot = keepInside(new Vector2(xGuess, yGuess));
            }
            else if (!hardMode && ball.getX() < (pitch.getCenterX() + 40) && ball.getVelocity().getX() < 40) {
                // Easy bot hangs back more than the hard bot
                double homeishX = pitch.getRightKickoffX();
                double homeishY = pitch.getCenterY();
                xGuess = homeishX;
                yGuess = homeishY + ((ball.getY() - homeishY) * 0.4);
                moveSpot = keepInside(new Vector2(xGuess, yGuess));
            }
            else {
                double sideGap = hardMode ? 20 : 30;
                Vector2 spot = ball.getPosition().copy().subtract(kickDir.copy().scale(sideGap));
                Vector2 littleSideMove = new Vector2(-kickDir.getY(), kickDir.getX()).scale(10);

                // Tries to stop wall pinning the top or bottom the bot sneaks in from a slight angle.
                if (ball.getY() < (pitch.getTop() + 70)) {
                    spot.add(littleSideMove);
                }
                else if (ball.getY() > (pitch.getBottom() - 70)) {
                    spot.subtract(littleSideMove);
                }

                if (hardMode) {
                    double xLook = ball.getX() + (ball.getVelocity().getX() * 0.2);
                    double yLook = ball.getY() + (ball.getVelocity().getY() * 0.2);
                    if (xLook > (pitch.getCenterX() + 40) || ball.getVelocity().getX() > 70) {
                        spot.set(Math.max(spot.getX(), xLook - 10), yLook);
                    }
                }

                moveSpot = keepInside(spot);
            }
        }
        
        bot.setInput(bot.getY() > moveSpot.getY(), bot.getY() < moveSpot.getY(), bot.getX() > moveSpot.getX(), bot.getX() < moveSpot.getX());
        tryKick(hardMode);
    }

    private Vector2 getWallKickDirection() {
        // Zones where wall logic should take over
        double rightLine = pitch.getRight() - (ball.getRadius() + 10);
        double topLine = pitch.getTop() + (ball.getRadius() + 20);
        double bottomLine = pitch.getBottom() - (ball.getRadius() + 20);
        boolean byRight = ball.getX() >= rightLine;
        boolean byTop = ball.getY() <= topLine;
        boolean byBottom = ball.getY() >= bottomLine;

        if (byRight && byTop) {
            return new Vector2(1, 1).normalise();
        }

        if (byRight && byBottom) {
            return new Vector2(1, -1).normalise();
        }

        if (byRight) {
            // On the right wall we bounce it back off the same wall on purpose
            double wiggle = (pitch.getCenterY() - ball.getY()) * 0.02;
            if (Math.abs(wiggle) < 0.3) {
                wiggle = (ball.getY() < pitch.getCenterY()) ? 0.3 : -0.3;
            }
            return new Vector2(1, wiggle).normalise();
        }

        if (byTop) {
            return new Vector2(-0.7, -1).normalise();
        }

        if (byBottom) {
            return new Vector2(-0.7, 1).normalise();
        }

        return null;
    }

    // Makes sure target never ends up off the pitch
    private Vector2 keepInside(Vector2 maybeSpot) {
        double minX = pitch.getLeft() + bot.getRadius();
        double maxX = pitch.getRight() - bot.getRadius();
        double minY = pitch.getTop() + bot.getRadius();
        double maxY = pitch.getBottom() - bot.getRadius();

        return new Vector2(
            Math.max(minX, Math.min(maxX, maybeSpot.getX())),
            Math.max(minY, Math.min(maxY, maybeSpot.getY())));
    }

    private void tryKick(boolean hardMode) {
        Vector2 toBall = ball.getPosition().copy().subtract(bot.getPosition());
        Vector2 wallKick = getWallKickDirection();
        double reach = bot.getRadius() + ball.getRadius() + 10;
        double yRoom = hardMode ? HARD_KICK_ROOM : EASY_KICK_ROOM;
        double xRoom = hardMode ? HARD_KICK_ROOM : EASY_KICK_ROOM;

        if (wallKick != null) {
            // near a wall the bot waits until it is actually lined up otherwise it just whacks the ball deeper into trouble
            double yDiff = bot.getY() - ball.getY();

            if (wallKick.getX() > 0) {
                // line it up first
                if ((wallKick.getY() > 0 && yDiff < 10) || (wallKick.getY() < 0 && yDiff > -10)) {
                    return;
                }
            }
            else if (Math.abs(wallKick.getY()) > Math.abs(wallKick.getX())) {
                if ((wallKick.getY() < 0 && yDiff < 10) || (wallKick.getY() > 0 && yDiff > -10)) {
                    return;
                }
            }
            else if (Math.abs(yDiff) < 20) {
                return;
            }
        }

        // Final contact check
        if (toBall.lengthSquared() <= (reach * reach) && toBall.getX() <= xRoom && Math.abs(toBall.getY()) <= yRoom) {
            bot.tryKickToward(ball, kickDir);
        }
    }
}
