package net.lordimass.assets.keyframes.parallel;

import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;
import org.jspecify.annotations.Nullable;

public abstract class ParallelSequenceKeyframe extends SequenceKeyframe {
    @Override
    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {

    }
}
