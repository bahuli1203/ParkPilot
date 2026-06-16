// ParkPilot - WebSocket STOMP Client Integration

let stompClient = null;

function connectWebSocket(callbacks = {}) {
    const socket = new SockJS('http://localhost:8080/ws');
    stompClient = Stomp.over(socket);

    // Disable debug logging to keep console clean unless needed
    stompClient.debug = null;

    stompClient.connect({}, function (frame) {
        console.log('Connected to WebSocket Broker: ' + frame);

        // 1. Subscribe to Live Slot Updates
        stompClient.subscribe('/topic/slots', function (message) {
            console.log('Slot Update received: ' + message.body);
            if (callbacks.onSlotUpdate) {
                callbacks.onSlotUpdate(message.body);
            }
        });

        // 2. Subscribe to Occupancy Updates
        stompClient.subscribe('/topic/occupancy', function (message) {
            console.log('Occupancy Log received: ' + message.body);
            if (callbacks.onOccupancyUpdate) {
                callbacks.onOccupancyUpdate(message.body);
            }
        });

        // 3. Subscribe to general system notices
        stompClient.subscribe('/topic/notifications', function (message) {
            console.log('Notification received: ' + message.body);
            showToast(message.body, "info");
            if (callbacks.onNotification) {
                callbacks.onNotification(message.body);
            }
        });
    }, function (error) {
        console.warn('WebSocket connection lost. Reconnecting in 5 seconds...', error);
        setTimeout(() => connectWebSocket(callbacks), 5000);
    });
}
