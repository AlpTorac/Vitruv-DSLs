package tools.vitruv.dsls.reactions.runtime.reactions;

import java.util.function.Supplier;

import tools.vitruv.dsls.reactions.runtime.structure.ChangePropagationAction;

public class WrappedReactionsReactionGenerator extends ReactionsChangePropagationActionGenerator {
    private String wrappedReactionBaseIDOverride;

    public WrappedReactionsReactionGenerator(Supplier<ChangePropagationAction> minimalActionGen) {
        super(minimalActionGen);
    }

    @Override
    protected ReactionsReactionWrapper getInstanceSample() {
        return (ReactionsReactionWrapper) super.getInstanceSample();
    }

    public WrappedReactionsReactionGenerator withWrappedReactionBaseIDOverride(String wrappedReactionBaseIDOverride) {
        this.wrappedReactionBaseIDOverride = wrappedReactionBaseIDOverride;
        return this;
    }

    public String getWrappedReactionBaseIDOverride() {
        return this.wrappedReactionBaseIDOverride;
    }

    @Override
    public WrappedReactionsReactionGenerator withBaseIDOverride(String baseIDOverride) {
        return (WrappedReactionsReactionGenerator) super.withBaseIDOverride(baseIDOverride);
    }

    public String getDefaultActionGenID() {
        return getWrappedReactionBaseIDOverride() != null ? getWrappedReactionBaseIDOverride()
                : this.getInstanceSample().getWrappedReactionDefaultID();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends ChangePropagationAction> T generateActionInstance() {
        var actionInstance = (ReactionsReactionWrapper) super.generateActionInstance();
        if (this.getWrappedReactionBaseIDOverride() != null) {
            actionInstance.setWrappedReactionIDOverride(getWrappedReactionBaseIDOverride());
        }
        return (T) actionInstance;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof WrappedReactionsReactionGenerator castedO) {
            return super.equals(castedO);
        }
        return false;
    }
}
