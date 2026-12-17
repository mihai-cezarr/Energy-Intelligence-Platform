import { useState } from 'react';

export default function CustomerSupportChat({ connected, messages, onSend }) {
    const [draft, setDraft] = useState('');

    function handleSubmit(event) {
        event.preventDefault();
        const question = draft.trim();
        if (question && onSend(question)) {
            setDraft('');
        }
    }

    return (
        <details className="support-chat">
            <summary>Customer support</summary>
            <div role="log" aria-label="Customer Support Chat">
                {messages.map(({ id, sender, text }) => (
                    <p key={id}><strong>{sender}:</strong> {text}</p>
                ))}
            </div>
            <form onSubmit={handleSubmit}>
                <label htmlFor="support-question">Ask a question</label>
                <input
                    id="support-question"
                    type="text"
                    value={draft}
                    onChange={(event) => setDraft(event.target.value)}
                />
                <button type="submit" disabled={!connected || !draft.trim()}>
                    Send question
                </button>
            </form>
            {!connected && <p role="status">Connecting to customer support ...</p>}
        </details>
    );
}