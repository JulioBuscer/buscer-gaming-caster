package com.buscer.caster.limits;

/** Cuántas veces al día puede llamar cada proyecto a la IA. */
public interface DailyBudget {

	/**
	 * Aparta una llamada. Con el 80 % del día gastado solo quedan para los momentos grandes.
	 * @return falso si no alcanza
	 */
	boolean take(String project, int dailyLimit, boolean big);

	/** Devuelve una llamada que al final no se hizo. */
	void giveBack(String project);

}
