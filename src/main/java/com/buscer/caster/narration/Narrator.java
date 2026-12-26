package com.buscer.caster.narration;

/** Quien pone las palabras. Puede tardar o fallar: de eso se encarga {@link NarratorGuard}. */
@FunctionalInterface
public interface Narrator {

	String narrate(Script script);

}
