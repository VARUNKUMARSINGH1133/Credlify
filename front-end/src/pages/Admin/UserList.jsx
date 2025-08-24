import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../component/Navbar';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const UserList = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [actionLoading, setActionLoading] = useState({}); 
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const fetchUsers = async () => {
    setLoading(true);
    setError('');
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`${API_BASE_URL}/get-user`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });
      if (!response.ok) {
        const data = await response.json();
        throw new Error(data.message || 'Failed to fetch users');
      }
      const data = await response.json();
      setUsers(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleAction = async (id, action) => {
    if (action === 'delete' && !window.confirm('Are you sure you want to delete this user?')) return;
    setActionLoading(prev => ({ ...prev, [id]: true }));
    setError('');
    setSuccess('');
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(
        `${API_BASE_URL}/verify-account/${id}?action=${action}`,
        {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        }
      );
      const result = await response.text();
      if (!response.ok) {
        throw new Error(result);
      }
      setSuccess(result);
      if (action === 'delete') {
        setUsers(users.filter(user => user.id !== id));
      } else if (action === 'verify') {
        setUsers(users.map(user =>
          user.id === id ? { ...user, accountVerified: true } : user
        ));
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setActionLoading(prev => ({ ...prev, [id]: false }));
    }
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <Navbar />
      <div className="max-w-4xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">All Users</h2>
        {loading && <div className="mb-4 text-gray-600">Loading users...</div>}
        {error && <div className="mb-4 text-red-600">{error}</div>}
        {success && <div className="mb-4 text-green-600">{success}</div>}
        <table className="min-w-full border">
          <thead>
            <tr className="bg-gray-100">
              <th className="py-2 px-4 border">ID</th>
              <th className="py-2 px-4 border">Username</th>
              <th className="py-2 px-4 border">Email</th>
              <th className="py-2 px-4 border">Phone</th>
              <th className="py-2 px-4 border">Role</th>
              <th className="py-2 px-4 border">Verified</th>
              <th className="py-2 px-4 border">Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.length === 0 ? (
              <tr>
                <td colSpan={7} className="py-4 text-center text-gray-500">No users found.</td>
              </tr>
            ) : (
              users.map(user => (
                <tr key={user.id} className="border-b">
                  <td className="py-2 px-4 border">{user.id}</td>
                  <td className="py-2 px-4 border">{user.username}</td>
                  <td className="py-2 px-4 border">{user.email}</td>
                  <td className="py-2 px-4 border">{user.phone}</td>
                  <td className="py-2 px-4 border">{user.role}</td>
                  <td className="py-2 px-4 border">
                    {user.accountVerified ? (
                      <span className="text-green-600 font-bold">Yes</span>
                    ) : (
                      <span className="text-red-600 font-bold">No</span>
                    )}
                  </td>
                  <td className="py-2 px-4 border flex flex-wrap gap-2">
                    <Link
                      to={`/admin/users/${user.id}`}
                      className="py-1 px-3 rounded bg-blue-500 text-white hover:bg-blue-600 transition mr-2"
                    >
                      View
                    </Link>
                    {!user.accountVerified && (
                      <button
                        className={`py-1 px-3 rounded bg-green-500 text-white hover:bg-green-600 transition ${actionLoading[user.id] ? 'opacity-50 cursor-not-allowed' : ''}`}
                        onClick={() => handleAction(user.id, 'verify')}
                        disabled={actionLoading[user.id]}
                      >
                        {actionLoading[user.id] ? 'Verifying...' : 'Verify'}
                      </button>
                    )}
                    <button
                      className={`py-1 px-3 rounded bg-red-500 text-white hover:bg-red-600 transition ${actionLoading[user.id] ? 'opacity-50 cursor-not-allowed' : ''}`}
                      onClick={() => handleAction(user.id, 'delete')}
                      disabled={actionLoading[user.id]}
                    >
                      {actionLoading[user.id] ? 'Deleting...' : 'Delete'}
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default UserList;