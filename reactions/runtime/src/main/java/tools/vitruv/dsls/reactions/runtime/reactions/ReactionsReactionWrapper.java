package tools.vitruv.dsls.reactions.runtime.reactions;

import java.util.function.Supplier;

import org.eclipse.emf.ecore.EObject;

import tools.vitruv.change.atomic.EChange;
import tools.vitruv.dsls.reactions.runtime.routines.RoutinesFacade;
import tools.vitruv.dsls.reactions.runtime.state.ReactionExecutionState;
import tools.vitruv.dsls.reactions.runtime.structure.AbstractChangePropagationAction;
import tools.vitruv.dsls.reactions.runtime.structure.ReactionsImportPath;

public abstract class ReactionsReactionWrapper extends ReactionBase {
    private static final String REACTIONS_REACTION_WRAPPER_CLASS_NAME_SUFFIX = "ReactionWrapper";
    private static final String REACTION_WRAPPER_NAME_SUFFIX = "Wrapper";
    private static final String REACTION_CLASS_NAME_SUFFIX = Reaction.class.getSimpleName();
    private Supplier<Reaction> reFunc;

    private String wrappedReactionIDOverride;
    private ReactionsImportPath wrappedReactionImportPath;
    private AbstractReactionsChangePropagationSpecification callerCps;

    public String getWrappedReactionIDOverride() {
        return wrappedReactionIDOverride;
    }

    public void setWrappedReactionIDOverride(String wrappedReactionIDOverride) {
        this.wrappedReactionIDOverride = wrappedReactionIDOverride;
    }

    protected void setWrappedReactionImportPath(String importPathString) {
        this.wrappedReactionImportPath = ReactionsImportPath.fromPathString(importPathString);
    }

    protected ReactionsImportPath getWrappedReactionImportPath() {
        return this.wrappedReactionImportPath;
    }

    public void setReFunc(Supplier<Reaction> reFunc) {
        this.reFunc = reFunc;
    }

    public void setCallerCps(AbstractReactionsChangePropagationSpecification callerCps) {
        this.callerCps = callerCps;
    }

    public AbstractReactionsChangePropagationSpecification getCallerCps() {
        return this.callerCps;
    }

    @Override
    public void execute(EChange<EObject> change, ReactionExecutionState executionState) {
        init();
        var re = reFunc.get();
        if (re instanceof AbstractChangePropagationAction castedRe) {
            castedRe.setCallHierarchyHaving(this);
        }
        if (this.getWrappedReactionIDOverride() != null && re instanceof AbstractChangePropagationAction castedRe) {
            castedRe.setID(this.getWrappedReactionIDOverride());
        }
        re.executeAction(change, executionState);
    }

    public void init() {
        setup();
    }

    public String getWrappedReactionDefaultID() {
        if (this.wrappedReactionIDOverride != null)
            return this.wrappedReactionIDOverride;

        var thisClassName = this.getClass().getSimpleName();
        return thisClassName.replaceAll(REACTIONS_REACTION_WRAPPER_CLASS_NAME_SUFFIX, REACTION_CLASS_NAME_SUFFIX);
    }

    /**
     * @return The default ID of this instance, which is (by default) not the same
     *         as the Reaction it wraps.
     */
    @Override
    public String getDefaultID() {
        var wrappedReactionDefaultID = getWrappedReactionDefaultID();

        if (wrappedReactionDefaultID != null) {
            return wrappedReactionDefaultID + REACTION_WRAPPER_NAME_SUFFIX;
        } else {
            return super.getDefaultID();
        }
    }

    @SuppressWarnings("unchecked")
    protected <T extends RoutinesFacade> T getWrappedReactionRoutinesFacade(ReactionExecutionState state) {
        return (T) getCallerCps().getRoutinesFacadesProvider(state).getRoutinesFacade(getWrappedReactionImportPath());
    }

    protected abstract void setup();
}
