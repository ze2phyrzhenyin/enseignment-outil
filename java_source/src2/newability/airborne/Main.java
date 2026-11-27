package newability.airborne;

import newability.airborne.arduino.ArduinoBridge;
import newability.airborne.proxy.AirborneIvyBridge;
import newability.airborne.proxy.ProxyNotificationFormatter;
import newability.airborne.rejeu.RejeuListener;
import newability.airborne.rejeu.RejeuService;
import newability.airborne.rejeu.RejeuServiceConfig;

/**
 * Standalone launcher for the airborne side.
 *
 * Small on purpose because most tests were launched from NetBeans.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int boundFlightId = Integer.getInteger("airborne.flightId", 4996);
        String ivyDomain = System.getProperty("airborne.ivy.domain", "224.255.255.255:2010");
        String appName = System.getProperty("airborne.app.name", "AirborneCodec");

        RejeuService service = new RejeuService(new RejeuServiceConfig(boundFlightId, ivyDomain, appName));
        AirborneIvyBridge ivyBridge = new AirborneIvyBridge(service, System.out::println);
        ArduinoBridge arduinoBridge = new ArduinoBridge(ivyBridge::broadcast, System.out::println);
        ivyBridge.setArduinoBridge(arduinoBridge);
        ProxyNotificationFormatter formatter = new ProxyNotificationFormatter();

        service.subscribe(new RejeuListener() {
            @Override
            public void onStatus(String status) {
                System.out.println(status);
            }

            @Override
            public void onEvent(newability.airborne.rejeu.model.RejeuEvent event) {
                String line = formatter.eventLine(event);
                if (!line.isBlank()) {
                    ivyBridge.broadcast(line);
                }
            }
        });

        try {
            service.connect();
            ivyBridge.start();
            arduinoBridge.start();
            System.out.println("Airborne System V3.2 connected.");
            System.out.println("Ground bridge listening on Ivy domain " + ivyDomain + ". Press Ctrl+C to stop.");
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                arduinoBridge.stop();
                ivyBridge.stop();
                service.disconnect();
            }, "airborne-shutdown"));
            Thread.currentThread().join();
        } catch (Exception e) {
            arduinoBridge.stop();
            ivyBridge.stop();
            service.disconnect();
            System.err.println("Unable to start airborne service: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }
}
