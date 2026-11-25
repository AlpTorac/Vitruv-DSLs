package tools.vitruv.dsls.reactions.runtime.controlflows;

import java.util.LinkedHashMap;

import java.util.Map;

import org.eclipse.emf.ecore.EObject;

import tools.vitruv.change.atomic.EChange;
import tools.vitruv.dsls.reactions.runtime.reactions.AbstractReactionsChangePropagationSpecification;
import tools.vitruv.dsls.reactions.runtime.reactions.ChangePropagationActionGenerator;
import tools.vitruv.dsls.reactions.runtime.state.ReactionExecutionState;

public class CompositeControlFlow extends ControlFlowBase {
    private final Map<ChangePropagationActionGenerator, AbstractReactionsChangePropagationSpecification> cpsToGen = new LinkedHashMap<>();

    public void addControlFlowCall(AbstractReactionsChangePropagationSpecification originatingCPS,
            ChangePropagationActionGenerator cfGen) {
        this.cpsToGen.put(cfGen, originatingCPS);
    }

    @Override
    public void propagateChange(EChange<EObject> change, ReactionExecutionState state) {
        for (var e : cpsToGen.entrySet()) {
            var gen = e.getKey();
            var cps = e.getValue();

            var cf = (ControlFlowBase) gen.generateActionInstance();
            cf.setCallHierarchyHaving(this);
            /*
             * If there is an originatingCPS for a cfGen, use that CPS while executing the
             * generated cf. Doing so executes the cf as if it were executed from its
             * originatingCPS.
             */
            ReactionExecutionState cfState = state;
            if (cps != null) {
                cfState = new ReactionExecutionState(
                        state.userInteractor(),
                        state.getCorrespondenceModel(),
                        state.getResourceAccess(),
                        cps);
            }

            cf.executeAction(change, cfState);
            this.addCalledAction(cf);
        }
    }
}
