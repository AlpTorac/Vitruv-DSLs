package tools.vitruv.dsls.reactions.runtime.routines;

import tools.vitruv.dsls.reactions.runtime.state.ReactionExecutionState;

public abstract class RoutinesFacadesProviderBase implements RoutinesFacadesProvider {
  private ReactionExecutionState executionState;

  /**
   * Creates a new {@link AbstractRoutinesFacadesProvider}.
   *
   * @param executionState - {@link ReactionExecutionState}
   */
  protected RoutinesFacadesProviderBase(ReactionExecutionState executionState) {
    this.executionState = executionState;
  }

  public ReactionExecutionState getExecutionState() {
    return executionState;
  }

  public void setExecutionState(ReactionExecutionState executionState) {
    this.executionState = executionState;
  }
}
