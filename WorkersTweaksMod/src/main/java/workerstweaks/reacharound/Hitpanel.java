package workerstweaks.reacharound;

import net.minecraft.core.util.helper.Side;
import workerstweaks.helper.Vec3d;

/**
 * Represents an interactive 3D hitpanel attached to a block face.
 * Performs 3D AABB ray-intersection detection to enable reacharound block placement.
 */
public class Hitpanel {

    public enum Type {
        REACHAROUND_16X4
    }

    public final Type type;
    public final double minX, minY, minZ;
    public final double maxX, maxY, maxZ;
    public final int targetX, targetY, targetZ;
    public final int parentX, parentY, parentZ;
    public final Side side;

    public Hitpanel(Type type, double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
                    int parentX, int parentY, int parentZ, int targetX, int targetY, int targetZ, Side side) {
        this.type = type;
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
        this.parentX = parentX;
        this.parentY = parentY;
        this.parentZ = parentZ;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.side = side;
    }

    /**
     * Checks if a 3D ray (origin + dir * t) intersects this hitpanel's bounding box.
     * Returns distance t if hit, or -1 if miss.
     */
    public double intersectRay(Vec3d origin, Vec3d dir, double maxDistance) {
        double tMinX = (minX - origin.x()) / (dir.x() == 0 ? 1e-8 : dir.x());
        double tMaxX = (maxX - origin.x()) / (dir.x() == 0 ? 1e-8 : dir.x());
        if (tMinX > tMaxX) { double temp = tMinX; tMinX = tMaxX; tMaxX = temp; }

        double tMinY = (minY - origin.y()) / (dir.y() == 0 ? 1e-8 : dir.y());
        double tMaxY = (maxY - origin.y()) / (dir.y() == 0 ? 1e-8 : dir.y());
        if (tMinY > tMaxY) { double temp = tMinY; tMinY = tMaxY; tMaxY = temp; }

        if ((tMinX > tMaxY) || (tMinY > tMaxX)) return -1;

        double tNear = Math.max(tMinX, tMinY);
        double tFar = Math.min(tMaxX, tMaxY);

        double tMinZ = (minZ - origin.z()) / (dir.z() == 0 ? 1e-8 : dir.z());
        double tMaxZ = (maxZ - origin.z()) / (dir.z() == 0 ? 1e-8 : dir.z());
        if (tMinZ > tMaxZ) { double temp = tMinZ; tMinZ = tMaxZ; tMaxZ = temp; }

        if ((tNear > tMaxZ) || (tMinZ > tFar)) return -1;

        tNear = Math.max(tNear, tMinZ);

        if (tNear >= 0 && tNear <= maxDistance) {
            return tNear;
        }

        return -1;
    }
}
