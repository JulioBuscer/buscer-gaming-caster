package com.buscer.caster.narration;

/** La IA no dio una frase a tiempo. */
public class NarrationFailedException extends Exception {

	public enum Cause {

		/** Tardó más del plazo. */
		TIMEOUT(true),
		/** Respondió con un error. */
		ERROR(true),
		/** Ha fallado mucho: no se le llamó. */
		PAUSED(false),
		/** Ya hay demasiadas llamadas a la vez: no se le llamó. */
		BUSY(false);

		private final boolean called;

		Cause(boolean called) {
			this.called = called;
		}

		/** Si la IA llegó a recibir la petición y, por tanto, pudo gastar cuota. */
		public boolean called() {
			return this.called;
		}

	}

	private final Cause reason;

	NarrationFailedException(Cause reason) {
		super(reason.name());
		this.reason = reason;
	}

	public Cause reason() {
		return this.reason;
	}

}
