import { useEffect, useState } from 'react';
import {
    Bar,
    BarChart,
    CartesianGrid,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis,
} from 'recharts';
import api from '../../api/axiosConfig';
import './MyDevicesConsumption.css';

const dateFormatter = new Intl.DateTimeFormat('sv-SE', {
    timeZone: 'Europe/Bucharest',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
});

const formatHour = (hour) => `${String(hour).padStart(2, '0')}:00`;
const formatKwh = new Intl.NumberFormat(undefined, { maximumFractionDigits: 6 });

export default function MyDevicesConsumption() {
    const [date, setDate] = useState(() => dateFormatter.format(new Date()));
    const [readings, setReadings] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        if (!date) return;

        const request = new AbortController();
        setLoading(true);
        setError('');

        api.get('/api/monitoring/consumption', {
            params: { date },
            signal: request.signal,
        })
            .then(({ data }) => {
                if (!request.signal.aborted) setReadings(data);
            })
            .catch(() => {
                if (!request.signal.aborted) {
                    setError('Could not load consumption for this date.');
                }
            })
            .finally(() => {
                if (!request.signal.aborted) setLoading(false);
            });

        return () => request.abort();
    }, [date]);

    return (
        <main className="console-page">
            <header className="page-heading">
                <div><h1>Energy consumption</h1><p>Hourly readings from your assigned devices.</p></div>
            </header>

            <section className="panel consumption-card" aria-label="Daily consumption chart">
                <div className="consumption-controls">
                    <label htmlFor="consumption-date">Select a date</label>
                    <input
                        id="consumption-date"
                        type="date"
                        value={date}
                        onChange={(event) => setDate(event.target.value)}
                    />
                </div>

                {!date && <p>Select a date to view consumption.</p>}
                {date && loading && <p role="status">Loading consumption…</p>}
                {date && error && <p role="alert">{error}</p>}

                {date && !loading && !error && (
                    <div>
                        <div className="daily-total"><span>Daily total</span><strong>{formatKwh.format(readings.reduce((total, reading) => total + Number(reading.totalKwh || 0), 0))} kWh</strong></div>
                        <div className="consumption-chart">
                        <ResponsiveContainer width="100%" height="100%">
                            <BarChart data={readings} margin={{ top: 12, right: 12 }}>
                                <CartesianGrid stroke="#344a66" strokeDasharray="3 3" vertical={false} />
                                <XAxis dataKey="hourOfDay" tickFormatter={formatHour} minTickGap={24} tick={{ fill: "#b9c9de", fontSize: 12 }} stroke="#597895" />
                                <YAxis
                                    domain={[0, 'auto']}
                                    tick={{ fill: '#b9c9de', fontSize: 12 }}
                                    stroke="#597895"
                                    label={{ value: 'kWh', angle: -90, position: 'insideLeft', fill: '#b9c9de' }}
                                />
                                <Tooltip
                                    labelFormatter={formatHour}
                                    contentStyle={{ background: "#101d31", borderColor: "#597895" }}
                                    itemStyle={{ color: "#ffc46b" }}
                                    formatter={(value) => [`${formatKwh.format(value)} kWh`, 'Consumption']}
                                />
                                <Bar dataKey="totalKwh" name="Consumption" fill="#64d8ff" />
                            </BarChart>
                        </ResponsiveContainer>
                        </div>
                    </div>
                )}
            </section>
        </main>
    );
}
