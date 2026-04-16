public class CollisionMath {
    public static boolean resolveCircleCollision(GameObject firstObject, GameObject secondObject, double restitution) {
        Vector2 centreOffset = secondObject.getPosition().copy().subtract(firstObject.getPosition());
        double minimumDistance = firstObject.getRadius() + secondObject.getRadius();
        double distanceSquared = centreOffset.lengthSquared();

        if (distanceSquared == 0) {
            // if both circles land right on top of each other this gives it a direction
            centreOffset.set(1, 0);
            distanceSquared = 1;
        }

        if (distanceSquared >= (minimumDistance * minimumDistance)) {
            // return now if they are not actually touching
            return false;
        }

        double distance = Math.sqrt(distanceSquared);
        Vector2 collisionNormal = centreOffset.scale(1.0 / distance);

        double inverseMassFirst = 1.0 / firstObject.getMass();
        double inverseMassSecond = 1.0 / secondObject.getMass();
        double totalInverseMass = inverseMassFirst + inverseMassSecond;
        double overlapDistance = minimumDistance - distance;

        // move both circles apart before changing their speed
        firstObject.getPosition().subtract(collisionNormal.copy().scale(
            overlapDistance * (inverseMassFirst / totalInverseMass)));
        secondObject.getPosition().add(collisionNormal.copy().scale(
            overlapDistance * (inverseMassSecond / totalInverseMass)));

        Vector2 relativeVelocity = secondObject.getVelocity().copy().subtract(firstObject.getVelocity());
        double velocityAlongNormal = relativeVelocity.dot(collisionNormal);

        if (velocityAlongNormal < 0) {
            // if they are moving apart already we leave it alone
            double impulseMagnitude = -((1 + restitution) * velocityAlongNormal) / totalInverseMass;
            Vector2 impulse = collisionNormal.copy().scale(impulseMagnitude);

            firstObject.getVelocity().subtract(impulse.copy().scale(inverseMassFirst));
            secondObject.getVelocity().add(impulse.copy().scale(inverseMassSecond));
        }

        return true;
    }
}
