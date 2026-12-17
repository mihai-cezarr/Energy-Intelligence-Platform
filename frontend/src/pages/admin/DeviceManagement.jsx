import React, {useState, useEffect} from 'react';
import api from '../../api/axiosConfig';

const DeviceManagement = () => {


    // component state
    const [users, setUsers] = useState([]);
    const [editingId, setEditingId] = useState(null);   // null => create ; UUID => update
    const [devices, setDevices] = useState([]);

    // form input state
    const [form, setForm] = useState({
        name: '',
        description: '',
        maxConsumption: '',
        address: '',
    });

    // store the selected userId for the device assign PUT /api/devices/{deviceId}/assign/{userId}
    const [selectedUserAssign, setSelectedUserAssign] = useState({});

    // fetch devices and users on load
    const loadData = async () => {

        try{
            const [devicesRes, usersRes] = await Promise.all([  // Promise => waits for the completion of both GET calls
                api.get('/api/devices'),
                api.get('/api/users'),
            ]);
            setDevices(devicesRes.data);
            setUsers(usersRes.data);
        }catch(err){
            console.error(err);
            alert('Failed to load devices or users !');
        }
    };

    useEffect(() => {   // load the users and devices each time the page loads
        loadData();
    }, []);

    // submit, create or edit
    const handleSubmit = async (e) => {
        e.preventDefault();

        try{
            if(editingId){
                // edit => PUT /api/devices/{id}
                await api.put(`/api/devices/${editingId}`, {
                    name: form.name,
                    description: form.description,
                    maxConsumption: parseFloat(form.maxConsumption),
                    address: form.address,
                });
                alert('Device updated successfully !');
            }else{
                // create => POST /api/devices
                await api.post('/api/devices', {
                    name: form.name,
                    description: form.description,
                    maxConsumption: parseFloat(form.maxConsumption),
                    address: form.address,
                });
                alert('Device created successfully !');
            }
            resetForm();
            loadData();
        }catch(err){
            console.error(err);
            alert('Error saving device: ' + (err.response?.data?.message || 'Check input fields !'));
        }
    };

    // when a device is selected => complete the form with its data
    const handleEditClick = (d) => {
        setEditingId(d.id);
        setForm({
            name: d.name,
            description: d.description || '',
            maxConsumption: d.maxConsumption || '',
            ddress: d.address || '',
        });
    }

    // delete a device
    const handleDelete = async (id) => {
        if(!window.confirm('Delete the selected device ?')) return;

        try{
            await api.delete(`/api/devices/${id}`);
            loadData();
        }catch(err){
            alert('Failed to delete device !');
        }
    };

    // assign device to user PUT /api/devices/{deviceId}/assign/{userId}
    const handleAssign = async (deviceId) => {
        const userId = selectedUserAssign[deviceId];
        if(!userId){
            alert('Please select a user before assignation !');
            return;
        }

        try{
            await api.put(`/api/devices/${deviceId}/assign/${userId}`);
            alert('Device assigned successfully !');
            loadData();
        }catch(err){
            alert('Failed to assign device !');
        }
    };

    // unassign a device PUT /api/devices/{deviceId}/unassign
    const handleUnassign = async (deviceId) => {
        if(!window.confirm('Unassign the selected device ?')) return;

        try{
            await api.put(`/api/devices/${deviceId}/unassign`);
            alert('Device unassigned successfully !');
            loadData();
        }catch(err){
            alert('Failed to unassign device !');
        }
    }

    const resetForm = () => {
        setEditingId(null);
        setForm({name: '', description: '', maxConsumption: '', address: ''});
    };

    // helper to return the username based on userId
    const getUserName = (userId) => {
        const found = users.find((u) => u.id === userId);
        return found ? `${found.username} (${found.role})` : 'Unassigned';
    };

    return (
        <main className="console-page">
            <header className="page-heading"><h1>Device management</h1></header>
            {/* Create / Edit form */}
            <div className="panel editor-panel">
                <h3>{editingId ? 'Edit Device' : 'Add New Device'}</h3>
                <form onSubmit={handleSubmit}>
                    <div style={{ marginBottom: '8px' }}>
                        <label>Device Name: </label>
                        <input
                            type="text"
                            required
                            value={form.name}
                            onChange={(e) => setForm({ ...form, name: e.target.value })}
                        />
                    </div>
                    <div style={{ marginBottom: '8px' }}>
                        <label>Description: </label>
                        <input
                            type="text"
                            value={form.description}
                            onChange={(e) => setForm({ ...form, description: e.target.value })}
                        />
                    </div>
                    <div style={{ marginBottom: '8px' }}>
                        <label>Max Consumption (kWh): </label>
                        <input
                            type="number"
                            step="0.1"
                            required
                            value={form.maxConsumption}
                            onChange={(e) => setForm({ ...form, maxConsumption: e.target.value })}
                        />
                    </div>
                    <div style={{ marginBottom: '12px' }}>
                        <label>Address: </label>
                        <input
                            type="text"
                            value={form.address}
                            onChange={(e) => setForm({ ...form, address: e.target.value })}
                        />
                    </div>
                    <button type="submit" style={{ marginRight: '10px' }}>
                        {editingId ? 'Save Changes' : 'Create Device'}
                    </button>
                    {editingId && <button type="button" onClick={resetForm}>Cancel</button>}
                </form>
            </div>
            {/* table with all devices */}
            <h3>All Devices</h3>
            <div className="table-scroll">
            <table>
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Description</th>
                        <th>Max Cons. (kWh)</th>
                        <th>Address</th>
                        <th>Assigned User</th>
                        <th>Assign / Unassign</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {devices.map((d) => (
                        <tr key={d.id}>
                            <td><strong>{d.name}</strong></td>
                            <td>{d.description || '-'}</td>
                            <td>{d.maxConsumption}</td>
                            <td>{d.address || '-'}</td>
                            <td>
                                <span className={d.userId ? "assigned-label" : "muted"}>
                                    {getUserName(d.userId)}
                                </span>
                            </td>
                            <td>
                                {d.userId ? (
                                    <button onClick={() => handleUnassign(d.id)}>Unassign</button>
                                ) : (
                                    <div style={{ display: 'flex', gap: '5px' }}>
                                        <select
                                            value={selectedUserAssign[d.id] || ''}
                                            onChange={(e) => setSelectedUserAssign({ ...selectedUserAssign, [d.id]: e.target.value })}
                                        >
                                            <option value="">-- Select user --</option>
                                            {users.map((u) => (
                                                <option key={u.id} value={u.id}>
                                                    {u.username} ({u.role})
                                                </option>
                                            ))}
                                        </select>
                                        <button onClick={() => handleAssign(d.id)}>Assign</button>
                                    </div>
                                )}
                            </td>
                            <td>
                                <button onClick={() => handleEditClick(d)} style={{ marginRight: '5px' }}>Edit</button>
                                <button className="danger-button" onClick={() => handleDelete(d.id)}>Delete</button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
            </div>
        </main>
    );
};

export default DeviceManagement;