import { useEffect, useState } from 'react';
import api from '../api/axiosConfig';

export default function HumanSupportChat({ isAdmin, connected, events, onSend }) {
    const [selectedClient, setSelectedClient] = useState('');
    const [draft, setDraft] = useState('');

    const [usernamesById, setUsernamesById] = useState({});

    useEffect(() => {   // used for obtaining the users' usernames for displaying when selecting a conversation from the admin dashboard
        if (!isAdmin) return;

        const controller = new AbortController();

        api.get('/api/users', { signal: controller.signal })
            .then(({ data }) => {
                setUsernamesById(
                    Object.fromEntries(data.map(({ id, username }) => [id, username]))
                );
            })
            .catch((error) => {
                if (!controller.signal.aborted) {
                    console.warn('Could not load conversation usernames', error);
                }
            });

        return () => controller.abort();
    }, [isAdmin]);

    const clientIds = [...new Set(events.map((event) => event.clientId))];
    const activeClient = selectedClient || clientIds[0] || '';
    const visibleEvents = isAdmin
        ? events.filter((event) => event.clientId === activeClient)
        : events;

    function handleSubmit(event) {
        event.preventDefault();

        const text = draft.trim();
        if (!text || (isAdmin && !activeClient)) return;

        if (onSend(text, isAdmin ? activeClient : undefined)) {
            setDraft('');
        }
    }

    return (
        <details className="support-chat">
            <summary>{isAdmin ? 'Support inbox' : 'Talk to an administrator'}</summary>

            {isAdmin && clientIds.length > 0 && (
                <label>
                    Conversation
                    <select
                        value={activeClient}
                        onChange={(event) => {
                            setSelectedClient(event.target.value);
                            setDraft('');
                        }}
                    >
                        {clientIds.map((clientId) => (
                            <option key={clientId} value={clientId}>
                                {usernamesById[clientId] || clientId}
                            </option>
                        ))}
                    </select>
                </label>
            )}

            {isAdmin && clientIds.length === 0 && (
                <p>Waiting for a client to start a conversation.</p>
            )}

            <div role="log" aria-label="Human support conversation">
                {visibleEvents.map((event) => (
                    <p key={event.messageId}>
                        <strong>{event.senderRole === 'ADMIN' ? 'Administrator' : 'Client'}</strong>
                        {' — '}{event.text}
                    </p>
                ))}
            </div>

            <form onSubmit={handleSubmit}>
                <label htmlFor="human-support-message">Message</label>
                <input
                    id="human-support-message"
                    type="text"
                    maxLength={2000}
                    value={draft}
                    onChange={(event) => setDraft(event.target.value)}
                />
                <button
                    type="submit"
                    disabled={!connected || !draft.trim() || (isAdmin && !activeClient)}
                >
                    Send message
                </button>
            </form>

            {!connected && <p role="status">Connecting to support ...</p>}
        </details>
    );
}