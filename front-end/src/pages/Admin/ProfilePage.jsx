import React, { useEffect, useState } from 'react';
import Navbar from '../../component/Navbar';
import { decodeUserFromToken } from '../../utils/jwtutils';
import AddUserForm from './AddUserForm';
import { Link } from 'react-router-dom';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const ProfilePage = () => {
  const [profile, setProfile] = useState(null);
  const [error, setError] = useState(null);

  const [showAddUser, setShowAddUser] = useState(false);
  const [addUserLoading, setAddUserLoading] = useState(false);
  const [addUserError, setAddUserError] = useState('');
  const [addUserSuccess, setAddUserSuccess] = useState('');

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) {
      setError('Not authenticated');
      return;
    }

    const userObj = decodeUserFromToken(token);
    if (!userObj || !userObj.userId) {
      setError('Invalid token');
      return;
    }

    if (userObj.role !== 'ADMIN') {
      setError('Access denied: Admins only');
      return;
    }

    fetch(`${API_BASE_URL}/profile/me/${userObj.userId}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
      .then(res => {
        if (res.status === 401 || res.status === 403) {
          throw new Error('Unauthorized');
        }
        if (!res.ok) {
          throw new Error('Profile not found');
        }
        return res.json();
      })
      .then(data => {
        setProfile(data);
      })
      .catch(err => setError(err.message));
  }, []);

  const handleAddUser = async (userData) => {
    setAddUserLoading(true);
    setAddUserError('');
    setAddUserSuccess('');
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`${API_BASE_URL}/add-owner`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(userData)
      });
      if (!response.ok) {
        const data = await response.json();
        throw new Error(data.message || 'Failed to add user');
      }
      setAddUserSuccess('User added successfully!');
      setShowAddUser(false);
    } catch (err) {
      setAddUserError(err.message);
    } finally {
      setAddUserLoading(false);
    }
  };

  if (error)
    return (
      <div className="flex items-center justify-center h-screen bg-gradient-to-br from-gray-100 to-gray-300">
        <div className="bg-white shadow-xl rounded-lg px-8 py-6 text-red-600 font-semibold animate-bounce">
          {error}
        </div>
      </div>
    );

  if (!profile)
    return (
      <div className="flex items-center justify-center h-screen bg-gradient-to-br from-gray-100 to-gray-300">
        <div className="bg-white shadow-xl rounded-lg px-8 py-6 text-gray-600 font-semibold animate-pulse">
          Loading...
        </div>
      </div>
    );

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-100 to-gray-300">
      <Navbar />
      <div className="max-w-2xl mx-auto mt-10 bg-white shadow-2xl rounded-2xl p-8 animate-fade-in">
        {/* Profile Header */}
        <div className="flex items-center mb-6">
          <div className="rounded-full shadow-lg mr-4 border-4 border-green-200 w-16 h-16 flex items-center justify-center bg-green-100 text-green-700 font-bold text-xl">
            {profile.username ? profile.username.charAt(0).toUpperCase() : "A"}
          </div>
          <h2 className="text-3xl font-extrabold text-gray-800 tracking-tight">
            Admin Profile
          </h2>
          <span
            className={`ml-4 px-3 py-1 rounded-full text-sm font-semibold ${
              profile.accountVerified ? "bg-green-100 text-green-700" : "bg-red-100 text-red-700"
            }`}
          >
            {profile.accountVerified ? "Verified" : "Not Verified"}
          </span>
        </div>

        {/* Profile Info */}
        <div className="grid grid-cols-2 gap-x-6 gap-y-3 mb-8">
          <div>
            <span className="font-semibold text-gray-700">Email:</span>
            <span className="ml-2">{profile.email}</span>
          </div>
          <div>
            <span className="font-semibold text-gray-700">Username:</span>
            <span className="ml-2">{profile.username}</span>
          </div>
          <div>
            <span className="font-semibold text-gray-700">Phone:</span>
            <span className="ml-2">{profile.phone}</span>
          </div>
          <div>
            <span className="font-semibold text-gray-700">Role:</span>
            <span className="ml-2 uppercase">{profile.role}</span>
          </div>
        </div>

        {/* Admin Actions */}
        <div className="mb-8 grid grid-cols-2 gap-4">
          <button
            className="py-2 px-4 bg-green-600 text-white rounded-lg font-semibold shadow transition-all duration-200 hover:bg-green-700 hover:scale-105 hover:shadow-xl"
            onClick={() => setShowAddUser(true)}
          >
            Add User
          </button>
          <Link
            to="/admin/users"
            className="py-2 px-4 bg-blue-500 text-white rounded-lg font-semibold shadow transition-all duration-200 hover:bg-blue-600 hover:scale-105 hover:shadow-xl text-center"
          >
            Manage Users
          </Link>
        </div>

        {/* Add User Form and Feedback */}
        {showAddUser && (
          <div className="mb-6">
            <AddUserForm
              onSubmit={handleAddUser}
              onCancel={() => setShowAddUser(false)}
              loading={addUserLoading}
              error={addUserError}
            />
          </div>
        )}
        {addUserSuccess && (
          <div className="text-green-600 font-semibold mt-4">{addUserSuccess}</div>
        )}

        {/* Business Profiles Section */}
        <h3 className="text-xl font-semibold mb-4 text-gray-800">
          Business Profiles
        </h3>
        <ul className="list-none space-y-2">
          {profile.businessProfiles && profile.businessProfiles.length > 0 ? (
            profile.businessProfiles.map(bp => (
              <li
                key={bp.id}
                className="bg-gray-50 rounded-lg px-4 py-3 shadow-sm flex items-center justify-between hover:bg-green-50 transition-all duration-150"
              >
                <div>
                  <span className="font-semibold text-green-700">{bp.businessName}</span>
                  <span className="text-gray-500 ml-2">(ID: {bp.id})</span>
                </div>
                <button
                  className="text-green-600 hover:text-green-900 font-semibold px-2 py-1 rounded transition"
                  onClick={() => alert(`Business ID: ${bp.id}`)}
                >
                  Details
                </button>
              </li>
            ))
          ) : (
            <li className="text-gray-500">No business profiles</li>
          )}
        </ul>
      </div>
    </div>
  );
};

export default ProfilePage;