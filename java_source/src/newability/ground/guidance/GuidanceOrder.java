package newability.ground.guidance;

import fr.liienac.statemachine.StateMachine;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

/**
 * State machine for the command send/receive workflow.
 */
public class GuidanceOrder extends StateMachine {

    private static final Duration ACK_TIMEOUT = Duration.seconds(10);

    private final GuidanceOrderView view;
    private final OrderSender sender;
    private final PauseTransition timeout = new PauseTransition(ACK_TIMEOUT);

    private GuidanceOrderDraft draft;
    private String lastMessage = "";

    public GuidanceOrder(GuidanceOrderView view, OrderSender sender) {
        this.view = view;
        this.sender = sender;
        timeout.setOnFinished(event -> handleEvent(new GuidanceEvents.Timeout("No airborne acknowledgement after "
                + Math.round(ACK_TIMEOUT.toSeconds()) + " seconds.")));
    }

    public void handleCommunicationStatus(String message) {
        String safeMessage = message == null ? "" : message;
        String lower = safeMessage.toLowerCase();
        if (safeMessage.startsWith("Command sent")
                || safeMessage.startsWith("Rejeu command sent")
                || (safeMessage.startsWith("Rejeu report") && safeMessage.contains("result=OK"))) {
            handleEvent(new GuidanceEvents.AckReceived(safeMessage));
        } else if (lower.contains("timeout") || lower.contains("unable") || lower.contains("error")) {
            handleEvent(new GuidanceEvents.Timeout(safeMessage));
        }
    }

    public final State idle = new State() {

        public final Transition<GuidanceEvents.InputOrder> inputOrder = new Transition<>() {
            @Override
            protected void action() {
                draft = evt.draft();
                lastMessage = "";
            }

            @Override
            protected State goTo() {
                return input;
            }
        };
    };

    public final State input = new State() {

        public final Transition<GuidanceEvents.ClickEnter> invalidEnter = new Transition<>() {
            @Override
            protected boolean guard() {
                return draft == null || !draft.isValid();
            }

            @Override
            protected State goTo() {
                return invalidInput;
            }
        };

        public final Transition<GuidanceEvents.ClickEnter> validEnter = new Transition<>() {
            @Override
            protected boolean guard() {
                return draft != null && draft.isValid();
            }

            @Override
            protected State goTo() {
                return confirmation;
            }
        };

        public final Transition<GuidanceEvents.InputOrder> inputOrder = new Transition<>() {
            @Override
            protected void action() {
                draft = evt.draft();
            }

            @Override
            protected State goTo() {
                return input;
            }
        };
    };

    public final State invalidInput = new State() {

        @Override
        protected void enter() {
            view.showInvalid(draft, () -> handleEvent(new GuidanceEvents.ClickOk()));
        }

        public final Transition<GuidanceEvents.ClickOk> clickOk = new Transition<>() {
            @Override
            protected State goTo() {
                return input;
            }
        };
    };

    public final State confirmation = new State() {

        @Override
        protected void enter() {
            view.showConfirmation(
                    draft,
                    () -> handleEvent(new GuidanceEvents.ClickYes()),
                    () -> handleEvent(new GuidanceEvents.ClickChange()));
        }

        public final Transition<GuidanceEvents.ClickChange> clickChange = new Transition<>() {
            @Override
            protected State goTo() {
                return input;
            }
        };

        public final Transition<GuidanceEvents.ClickYes> clickYes = new Transition<>() {
            @Override
            protected State goTo() {
                return orderSent;
            }
        };
    };

    public final State orderSent = new State() {

        @Override
        protected void enter() {
            String sendResult = sender.send(draft.order());
            if (isSendFailure(sendResult)) {
                handleEvent(new GuidanceEvents.Timeout(sendResult));
                return;
            }
            timeout.playFromStart();
        }

        @Override
        protected void leave() {
            timeout.stop();
        }

        public final Transition<GuidanceEvents.Timeout> timeoutEvent = new Transition<>() {
            @Override
            protected void action() {
                lastMessage = evt.message();
            }

            @Override
            protected State goTo() {
                return timeoutState;
            }
        };

        public final Transition<GuidanceEvents.AckReceived> ackReceived = new Transition<>() {
            @Override
            protected State goTo() {
                return idle;
            }
        };
    };

    public final State timeoutState = new State() {

        @Override
        protected void enter() {
            view.showTimeout(draft, lastMessage, () -> handleEvent(new GuidanceEvents.ClickOk()));
        }

        public final Transition<GuidanceEvents.ClickOk> clickOk = new Transition<>() {
            @Override
            protected State goTo() {
                return idle;
            }
        };
    };

    @FunctionalInterface
    public interface OrderSender {
        String send(newability.ground.communication.UplinkOrder order);
    }

    private boolean isSendFailure(String message) {
        String lower = message == null ? "" : message.toLowerCase();
        return lower.contains("failed")
                || lower.contains("not connected")
                || lower.contains("error");
    }
}
