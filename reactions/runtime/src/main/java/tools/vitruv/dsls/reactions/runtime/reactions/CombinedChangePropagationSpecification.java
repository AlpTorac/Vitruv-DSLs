package tools.vitruv.dsls.reactions.runtime.reactions;

import java.util.List;

import tools.vitruv.change.composite.MetamodelDescriptor;
import tools.vitruv.change.oinfo.oisi.OISIRegister;
import tools.vitruv.dsls.reactions.runtime.controlflows.CompositeControlFlow;
import tools.vitruv.dsls.reactions.runtime.routines.ComposedRoutinesFacadesProvider;
import tools.vitruv.dsls.reactions.runtime.routines.RoutinesFacadesProvider;
import tools.vitruv.dsls.reactions.runtime.state.ReactionExecutionState;

public class CombinedChangePropagationSpecification extends AbstractReactionsChangePropagationSpecification {
    private List<AbstractReactionsChangePropagationSpecification> cpss;

    public CombinedChangePropagationSpecification(MetamodelDescriptor sourceMetamodelDescriptor,
            MetamodelDescriptor targetMetamodelDescriptor) {
        super(sourceMetamodelDescriptor, targetMetamodelDescriptor);
    }

    public void setCPSs(List<AbstractReactionsChangePropagationSpecification> cpss) {
        this.cpss = List.copyOf(cpss);
        this.getActionContainer().clearAllGens();
        setupDefaultRootControlFlow(getRootControlFlowID());
        setup();
    }

    @Override
    protected void setup() {
        getCPSs().forEach(cps -> cps.getActionContainer().copyAbsentTo(getActionContainer()));
    }

    @Override
    protected void setupDefaultRootControlFlow(String rootCFID) {
        var cfGen = new ReactionsChangePropagationActionGenerator(() -> {
            var cf = new CompositeControlFlow();
            getCPSs().forEach(cps -> cf.addControlFlowCall(cps, cps
                    .getActionContainer().getAllIdToGenMap().get(cps.getRootControlFlowID())));
            return cf;
        }).withBaseIDOverride(rootCFID);
        this.getActionContainer().addAbsentActionGen(rootCFID, cfGen);
    }

    @Override
    protected RoutinesFacadesProvider createRoutinesFacadesProvider(ReactionExecutionState executionState) {
        var prov = new ComposedRoutinesFacadesProvider(executionState);
        getCPSs().forEach(cps -> prov.addProvider(cps.getRoutinesFacadesProvider(executionState)));
        return prov;
    }

    @Override
    public void setOISIRegister(OISIRegister oisiRegister) {
        super.setOISIRegister(oisiRegister);
        getCPSs().forEach(cps -> cps.setOISIRegister(oisiRegister));
    }

    /**
     * Since AbstractReactionsChangePropagationSpecification has to call setup()
     * within its constructor, there is no way to assign a value to it before the
     * setup() method is called.
     * 
     * This getter provides a way to keep the value of cpss non-null.
     */
    protected List<AbstractReactionsChangePropagationSpecification> getCPSs() {
        if (this.cpss == null) {
            this.cpss = List.of();
        }
        return this.cpss;
    }
}
