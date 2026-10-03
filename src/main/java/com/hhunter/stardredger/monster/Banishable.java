package com.hhunter.stardredger.monster;

/**
 * A sea threat that a warding lantern can drive away.
 */
public interface Banishable {
    /**
     * Makes the threat leave right away, with its own departure effects.
     */
    void banish();
}
