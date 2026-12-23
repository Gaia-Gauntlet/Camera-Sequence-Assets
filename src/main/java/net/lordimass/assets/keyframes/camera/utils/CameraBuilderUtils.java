package net.lordimass.assets.keyframes.camera.utils;

import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.modules.camera.CameraKeyframeBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import net.lordimass.assets.keyframes.camera.CameraCameraKeyframe;
import net.lordimass.assets.keyframes.camera.CameraKeyframe;
import net.lordimass.assets.keyframes.camera.CameraLookingAtKeyframe;
import org.joml.Vector3d;

import javax.annotation.Nullable;

public class CameraBuilderUtils {
    private CameraBuilderUtils() {}

    public static Rotation3f getLookForFrame(CameraCameraKeyframe frame, @Nullable PlayerRef playerRef) {
        Rotation3f look = frame.isRelativeToPlayer() && playerRef != null
            ? new Rotation3f(playerRef.getHeadRotation()).add(frame.getLookRadians())
            : frame.getLookRadians();
        look.x = frame.getLookRadians().x; // Pitch should never be relative.
        look.z = frame.getLookRadians().z; // Roll should never be relative.
        return look;
    }

    public static Vector3d getLookAtPointForFrame(CameraLookingAtKeyframe frame, @Nullable PlayerRef playerRef) {
        return frame.isRelativeToPlayer() && playerRef != null
            ? playerRef.getTransform().getPosition().add(frame.getLookAtPoint())
            : frame.getLookAtPoint();
    }

    public static Vector3d getPositionForFrame(CameraKeyframe frame, @Nullable PlayerRef playerRef) {
        if (frame instanceof CameraCameraKeyframe camFrame) {
            float yaw = playerRef != null ? playerRef.getHeadRotation().yaw() : 0;
            return camFrame.isRelativeToPlayer() && playerRef != null
                ? new Vector3d(playerRef.getTransform().getPosition()).add(new Vector3d(
                -camFrame.getPosition().x * Math.sin(yaw) + camFrame.getPosition().z * Math.cos(yaw),
                camFrame.getPosition().y,
                -camFrame.getPosition().x * Math.cos(yaw) - camFrame.getPosition().z * Math.sin(yaw)
            )) : camFrame.getPosition();
        } else {
            return frame.isRelativeToPlayer() && playerRef != null
                ? new Vector3d(playerRef.getTransform().getPosition()).add(frame.getPosition())
                : frame.getPosition();
        }
    }

    public static CameraKeyframeBuilder cloneKeyframeWithDuration(CameraKeyframeBuilder frame, float duration) {
        var builtFrame = frame.build();
        var newFrame = new CameraKeyframeBuilder(duration, builtFrame.easing);
        if (builtFrame.depthOfField != null)
            newFrame = newFrame.depthOfField(builtFrame.depthOfField);
        if (builtFrame.fov != null) newFrame = newFrame.fov(builtFrame.fov);
        if (builtFrame.look != null) newFrame = newFrame.look(
            new Rotation3f(builtFrame.look.pitch, builtFrame.look.yaw, builtFrame.look.roll)
        );
        if (builtFrame.lookAtPoint != null) newFrame = newFrame.lookAt(
            new Vector3d(builtFrame.lookAtPoint.x, builtFrame.lookAtPoint.y, builtFrame.lookAtPoint.z)
        );
        if (builtFrame.position != null) newFrame = newFrame.position(
            new Vector3d(builtFrame.position.x, builtFrame.position.y, builtFrame.position.z)
        );
        return newFrame;
    }
}
