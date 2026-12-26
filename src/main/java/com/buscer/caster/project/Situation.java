package com.buscer.caster.project;

/** Lo que pasó en la partida, ya comprobado y en palabras. */
public record Situation(String game, String moment, boolean big, String about, String text) {
}
