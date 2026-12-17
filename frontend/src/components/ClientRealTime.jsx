import { useEffect, useState, useRef } from 'react';
import { Client } from '@stomp/stompjs';
import { useAuth } from '../context/AuthContext';
import CustomerSupportChat from './CustomerSupportChat';
import HumanSupportChat from './HumanSupportChat';

export default function ClientRealTime() {
    const { token, isAdmin, isClient } = useAuth();
    const [alerts, setAlerts] = useState([]);
    const [chatEvents, setChatEvents] = useState([]);
    const clientRef = useRef(null);
    const [connected, setConnected] = useState(false);
    const [messages, setMessages] = useState([]);    

    useEffect(() => {
        if (!token) return;

        let active = true;
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const brokerURL = `${protocol}//${window.location.host}/websocket`;

        const client = new Client({
            brokerURL,
            connectHeaders: { Authorization: `Bearer ${token}` },
            reconnectDelay: 5000,
            onWebSocketClose: () => {
                if(active) setConnected(false);
            },
            onConnect: () => {
                if (!active) return;

                client.subscribe('/user/queue/alerts', (message) => {   // subscribe to receive devices alerts
                    if (active) {
                        const alert = JSON.parse(message.body);
                        const key = `${alert.deviceId}:${alert.consumptionDate}:${alert.hourOfDay}`;
                        // the key identifies a device and a hour
                        // we display each alert in a separate banner
                        setAlerts((current) => {
                            if (current.some((item) => item.key === key)) {
                                return current;
                            }

                            return [{ ...alert, key }, ...current];
                        });
                    }
                });

                client.subscribe('/user/queue/customer-support-replies', (message) => {     // subscription to the customer bot support
                    if(!active) return;

                    const {requestId, reply} = JSON.parse(message.body);
                    setMessages((current) => {
                        if(current.some((item) => item.id === requestId)) return current;
                        return [...current, {id: requestId, sender: 'Client-Support', text: reply}];
                    });
                });

                client.subscribe('/user/queue/support-chat', (message) => {         // subscription to the client-admin chat
                    if(!active) return;

                    const event = JSON.parse(message.body);
                    setChatEvents((current) =>
                        current.some((item) => item.messageId === event.messageId)
                        ? current
                        : [...current, event]
                    );

                });

                setConnected(true);
            },
        });

        clientRef.current = client;

        client.activate();

        return () => {
            active = false;
            clientRef.current = null;
            void client.deactivate();
        };
    }, [token]);

    function sendQuestion(question) {   // function to send a question from the logged user to the customer
    const client = clientRef.current;   // support microservice
    if (!client?.connected) return false;

    client.publish({
        destination: '/app/support/question',
        headers: {'content-type': 'application/json'},
        body: JSON.stringify({ question }),
    });

    setMessages((current) => [
        ...current,
        { id: crypto.randomUUID(), sender: 'You', text: question },
    ]);
    return true;
    }

    function sendChatMessage(text, clientId) {  // function to publish a message 
    const client = clientRef.current;
    if (!client?.connected) return false;

    client.publish({
        destination: '/app/support/chat',
        headers: { 'content-type': 'application/json' },
        body: JSON.stringify({ text, clientId }),
    });

    return true;
    }

    return (
        <>
            {alerts.map((alert) => (
                <aside key={alert.key} className="consumption-alert" role="alert">
                    <div>
                        <strong>Overconsumption alert</strong>
                        <p>
                            <b>{alert.deviceName?.trim() || 'Your device'}</b> used{' '}
                            <b>{alert.totalKwh} kWh</b> this hour, exceeding its{' '}
                            <b>{alert.limitKwh} kWh</b> limit.
                        </p>
                    </div>
                    <button
                        type="button"
                        onClick={() => setAlerts((current) =>
                            current.filter((item) => item.key !== alert.key)
                        )}
                    >
                        Dismiss
                    </button>
                </aside>
            ))}
            {isClient && ( 
                <CustomerSupportChat
                connected={connected}
                messages={messages}
                onSend={sendQuestion}
                />
            )}
            <HumanSupportChat
                isAdmin={isAdmin}
                connected={connected}
                events={chatEvents}
                onSend={sendChatMessage}
            />
           
        </>
    );
}
