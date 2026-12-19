package dev.fabmods.core.projector;

/** Which layers of a machine the Machine Projector shows. */
public enum LayerMode {
    /** Every layer. */
    ALL,
    /** The chosen layer and all below it. */
    UP_TO,
    /** Only the chosen layer. */
    ONLY
}
