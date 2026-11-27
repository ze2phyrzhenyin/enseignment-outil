package newability.airborne.arduino;

import java.util.function.Consumer;
import jssc.SerialPort;
import jssc.SerialPortEvent;
import jssc.SerialPortEventListener;
import jssc.SerialPortException;

class ArduinoSerialLink {

    private static final int BAUD_RATE = SerialPort.BAUDRATE_9600;

    private final Consumer<String> lineConsumer;
    private final StringBuilder lineBuffer = new StringBuilder();
    private SerialPort serialPort;

    ArduinoSerialLink(Consumer<String> lineConsumer) {
        this.lineConsumer = lineConsumer;
    }

    void open(String portName) throws SerialPortException {
        close();
        serialPort = new SerialPort(portName);
        serialPort.openPort();
        serialPort.setParams(
                BAUD_RATE,
                SerialPort.DATABITS_8,
                SerialPort.STOPBITS_1,
                SerialPort.PARITY_NONE);
        serialPort.setEventsMask(SerialPort.MASK_RXCHAR);
        serialPort.addEventListener(new SerialReader());
    }

    boolean isOpen() {
        return serialPort != null && serialPort.isOpened();
    }

    void writeLine(String line) throws SerialPortException {
        if (!isOpen()) {
            throw new SerialPortException("", "writeLine", "Serial port is not open");
        }
        serialPort.writeString(line + "\n");
    }

    void close() throws SerialPortException {
        lineBuffer.setLength(0);
        if (serialPort != null && serialPort.isOpened()) {
            serialPort.removeEventListener();
            serialPort.closePort();
        }
        serialPort = null;
    }

    private void acceptIncomingText(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\r') {
                continue;
            }
            if (c == '\n') {
                if (lineBuffer.length() > 0) {
                    lineConsumer.accept(lineBuffer.toString());
                    lineBuffer.setLength(0);
                }
                continue;
            }
            lineBuffer.append(c);
        }
    }

    private class SerialReader implements SerialPortEventListener {

        @Override
        public void serialEvent(SerialPortEvent event) {
            if (!event.isRXCHAR() || event.getEventValue() <= 0 || serialPort == null) {
                return;
            }

            try {
                String text = serialPort.readString(event.getEventValue());
                if (text != null) {
                    acceptIncomingText(text);
                }
            } catch (SerialPortException ex) {
                lineConsumer.accept("ERR|serial_read_failed|" + ex.getMessage());
            }
        }
    }
}
