import React, {useState, useEffect} from 'react';
import api from '../../api/axiosConfig';

const UserManagement = () => {


    // component state
    const [users, setUsers] = useState([]); // the users for ADMIN CRUD on users
    const [editingId, setEditingId] = useState(null);   // null => create ; UUID => update

    // form input state
    const [form, setForm] = useState({
        username: '',
        email: '',
        password: '',
        age: '',
        address: '',
        role: 'CLIENT',
    });

    // fetch all the users from GET /api/users
    const loadUsers = async () => {
        try{
            const response = await api.get('/api/users');
            setUsers(response.data);
        }catch(err){
            alert('Failed to load users !');
        }
    };

    // runs once when the page opens to fetch the users from the backend
    useEffect(() => {
        loadUsers();
    }, []);

    // handle update and create users form submit
    const handleUsersSubmit = async (e) => {
        e.preventDefault();

        try{
            if(editingId) {
                // edit mode => ADMIN updates users => PUT /api/users/{id}
                await api.put(`/api/users/${editingId}`, {
                    username: form.username,
                    email: form.email,
                    age: form.age ? parseInt(form.age) : null,
                    address: form.address,
                    role: form.role,
                });
                alert('User updated successfully !');
            }else{
                // create mode => ADMIN creates users => POST /api/auth/register
                await api.post('/api/auth/register', {
                    username: form.username,
                    password: form.password,
                    email: form.email,
                    age: form.age ? parseInt(form.age) : null,
                    address: form.address,
                    role: form.role,
                });
                alert('User created successfully !');
            }

            resetForm();    // reset form and reload the users table
            loadUsers();
        }catch(err){
            console.error(err);
            alert('Error saving user: ' + (err.response?.data?.message || 'Check validation constraints !'));
        }
    };

    // delete a user => DELETE /api/users/{id}
    const handleDelete = async (id) => {
        if(!window.confirm('Delete selected user ? (Also unassigns their devices)')) return;

        try{
            await api.delete(`/api/users/${id}`);
            loadUsers();
        }catch(err){
            alert('Failed to delete user ! ' + err.response?.data?.message);
        }
    };

    // fill form when Edit is clicked on a row
    const handleEditClick = (u) => {
        setEditingId(u.id);
        setForm({
            username: u.username,
            password: '',   // password not needed for edit
            email: u.email,
            age: u.age || '',
            address: u.address || '',
            role: u.role,
        });
    };

    // reset form back to Create mode
    const resetForm = () => {
        setEditingId(null);
        setForm({username: '',email: '',password: '',age: '',address: '',role: 'CLIENT'});
    };

    return (
        <main className="console-page">
            <header className="page-heading"><h1>User management</h1></header>
            {/* form to Create / Edit users (as ADMIN) */}
            <div className="panel editor-panel">
                <h3>{editingId ? 'Edit User' : 'Add New User'}</h3>
                <form onSubmit={handleUsersSubmit}>
                    <div style={{ marginBottom: '8px' }}>
                        <label>Username: </label>
                        <input
                            type="text"
                            required
                            value={form.username}
                            onChange={(e) => setForm({ ...form, username: e.target.value })}
                        />
                    </div>
                    <div style={{ marginBottom: '8px' }}>
                        <label>Email: </label>
                        <input
                            type="email"
                            required
                            value={form.email}
                            onChange={(e) => setForm({ ...form, email: e.target.value })}
                        />
                    </div>
                    {/* show password field only when creating a user */}
                    {!editingId && (
                        <div style={{ marginBottom: '8px' }}>
                            <label>Password (min 12 chars, 1 digit): </label>
                            <input
                                type="password"
                                required
                                value={form.password}
                                onChange={(e) => setForm({ ...form, password: e.target.value })}
                            />
                        </div>
                    )}
                    <div style={{ marginBottom: '8px' }}>
                        <label>Age: </label>
                        <input
                            type="number"
                            value={form.age}
                            onChange={(e) => setForm({ ...form, age: e.target.value })}
                        />
                    </div>
                    <div style={{ marginBottom: '8px' }}>
                        <label>Address: </label>
                        <input
                            type="text"
                            value={form.address}
                            onChange={(e) => setForm({ ...form, address: e.target.value })}
                        />
                    </div>
                    <div style={{ marginBottom: '12px' }}>
                        <label>Role: </label>
                        <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                            <option value="CLIENT">CLIENT</option>
                            <option value="ADMIN">ADMIN</option>
                        </select>
                    </div>
                    <button type="submit" style={{ marginRight: '10px' }}>
                        {editingId ? 'Save Changes' : 'Create User'}
                    </button>
                    {editingId && <button type="button" onClick={resetForm}>Cancel</button>}
                </form>
            </div>
            {/* users table (as ADMIN) */}
            <h3>All Users</h3>
            <div className="table-scroll">
            <table>
                <thead>
                    <tr>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Age</th>
                        <th>Address</th>
                        <th>Role</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {users.map((u) => (
                        <tr key={u.id}>
                            <td>{u.username}</td>
                            <td>{u.email}</td>
                            <td>{u.age || '-'}</td>
                            <td>{u.address || '-'}</td>
                            <td>{u.role}</td>
                            <td>
                                <button onClick={() => handleEditClick(u)} style={{ marginRight: '5px' }}>Edit</button>
                                <button className="danger-button" onClick={() => handleDelete(u.id)}>Delete</button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
            </div>
        </main>
    );

};

export default UserManagement;