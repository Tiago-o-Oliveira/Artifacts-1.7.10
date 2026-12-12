package artifacts.entity;

import java.util.List;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.Vec3;

import artifacts.common.Equipped;
import artifacts.item.ItemBaubleArtifact;

/** EntityAIAvoidEntity, restricted to players wearing an artifact (creepers fleeing Kitty Slippers). */
public class EntityAIAvoidWearer extends EntityAIBase {

    private final EntityCreature entity;
    private final ItemBaubleArtifact artifact;
    private final float distance;
    private final double farSpeed, nearSpeed;
    private EntityPlayer closest;
    private PathEntity path;

    public EntityAIAvoidWearer(EntityCreature entity, ItemBaubleArtifact artifact, float distance, double farSpeed,
        double nearSpeed) {
        this.entity = entity;
        this.artifact = artifact;
        this.distance = distance;
        this.farSpeed = farSpeed;
        this.nearSpeed = nearSpeed;
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        closest = null;
        double best = Double.MAX_VALUE;
        List<?> players = entity.worldObj.getEntitiesWithinAABB(EntityPlayer.class,
            entity.boundingBox.expand(distance, 3.0D, distance));
        for (Object o : players) {
            EntityPlayer p = (EntityPlayer) o;
            if (!p.isEntityAlive() || !Equipped.has(p, artifact) || !entity.getEntitySenses().canSee(p)) continue;
            double d = p.getDistanceSqToEntity(entity);
            if (d < best) {
                best = d;
                closest = p;
            }
        }
        if (closest == null) return false;
        Vec3 target = RandomPositionGenerator.findRandomTargetBlockAwayFrom(entity, 16, 7,
            Vec3.createVectorHelper(closest.posX, closest.posY, closest.posZ));
        if (target == null) return false;
        if (closest.getDistanceSq(target.xCoord, target.yCoord, target.zCoord) < closest.getDistanceSqToEntity(entity)) {
            return false;
        }
        path = entity.getNavigator().getPathToXYZ(target.xCoord, target.yCoord, target.zCoord);
        return path != null && path.isDestinationSame(target);
    }

    @Override
    public boolean continueExecuting() {
        return !entity.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        entity.getNavigator().setPath(path, farSpeed);
    }

    @Override
    public void resetTask() {
        closest = null;
    }

    @Override
    public void updateTask() {
        if (closest == null) return;
        entity.getNavigator().setSpeed(entity.getDistanceSqToEntity(closest) < 49.0D ? nearSpeed : farSpeed);
    }
}
