import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import UserNavbar from '../../component/Navbar';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const UserDetail = () => {
  const { id } = useParams();
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchUser = async () => {
      setLoading(true);
      setError('');
      try {
        const token = localStorage.getItem('token');
        const response = await fetch(`${API_BASE_URL}/get-user/${id}`, {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        });
        if (!response.ok) {
          const data = await response.json();
          throw new Error(data.message || 'Failed to fetch user');
        }
        const data = await response.json();
        setUser(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };
    fetchUser();
  }, [id]);

  if (loading) return <div className="min-h-screen bg-gray-100"><Navbar /><div className="max-w-xl mx-auto mt-10">Loading...</div></div>;
  if (error) return <div className="min-h-screen bg-gray-100"><Navbar /><div className="max-w-xl mx-auto mt-10 text-red-600">{error}</div></div>;
  if (!user) return null;

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">User Details</h2>
        <div className="space-y-3 mb-8">
          <p><span className="font-semibold text-gray-700">ID:</span> {user.id}</p>
          <p><span className="font-semibold text-gray-700">Username:</span> {user.username}</p>
          <p><span className="font-semibold text-gray-700">Email:</span> {user.email}</p>
          <p><span className="font-semibold text-gray-700">Phone:</span> {user.phone}</p>
          <p><span className="font-semibold text-gray-700">Role:</span> <span className="uppercase">{user.role}</span></p>
          <p>
            <span className="font-semibold text-gray-700">Account Verified:</span>
            <span className={user.accountVerified ? "text-green-600 font-bold" : "text-red-600 font-bold"}>
              {user.accountVerified ? 'Yes' : 'No'}
            </span>
          </p>
          <div>
            <span className="font-semibold text-gray-700">Business Profiles:</span>
            <ul className="list-disc list-inside space-y-2">
              {user.businessProfiles && user.businessProfiles.length > 0 ? (
                user.businessProfiles.map(bp => (
                  <li key={bp.id}>
                    {bp.businessName} <span className="text-gray-500">(ID: {bp.id})</span>
                  </li>
                ))
              ) : (
                <li className="text-gray-500">No business profiles</li>
              )}
            </ul>
          </div>
        </div>
        <Link to="/admin/users" className="py-2 px-4 bg-gray-500 text-white rounded hover:bg-gray-600 transition">
          Back to User List
        </Link>
      </div>
    </div>
  );
};

export default UserDetail;
