import React, {useState, useEffect} from 'react';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axiosConfig';
import { Link } from 'react-router-dom';


const MyDevices = () => {

    const { user } = useAuth();

    const [devices, setDevices] = useState([]);
    const [loading, setLoading] = useState(true);

    // fetch devices from backend
    const loadDevices = async () => {
        if(!user?.userId) return;
        setLoading(true);

        try{
            const response = await api.get(`/api/devices/user/${user.userId}`);
            setDevices(response.data);
        }catch(err){
            console.error(err);
            alert('Failed to load your assigned devices !');
        }finally{
            setLoading(false);
        }
    };

    useEffect(() => {
        loadDevices();
    }, [user?.userId]);

    return (
        <main className="console-page">
            <header className="page-heading">
                <div><h1>My devices</h1><p>Equipment assigned to {user?.username}.</p></div>
                {user?.role === "CLIENT" && <Link className="primary-button" to="/my-devices-consumption">View consumption</Link>}
            </header>
            {loading ? (
                <p>Loading your devices...</p>
            ) : devices.length === 0 ? (
                <div className="panel empty-state">
                    <p>No devices are currently assigned to your account.</p>
                </div>
            ) : (
                <div className="table-scroll">
                <table>
                    <thead>
                        <tr>
                            <th>Device Name</th>
                            <th>Description</th>
                            <th>Max Consumption (kWh)</th>
                            <th>Address</th>
                        </tr>
                    </thead>
                    <tbody>
                        {devices.map((d) => (
                            <tr key={d.id}>
                                <td><strong>{d.name}</strong></td>
                                <td>{d.description || '-'}</td>
                                <td>{d.maxConsumption}</td>
                                <td>{d.address || '-'}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
                </div>
            )}
        </main>
    );
};

export default MyDevices;