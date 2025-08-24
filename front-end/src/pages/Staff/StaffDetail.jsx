import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import UserNavbar from '../../component/UserNavbar';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const StaffDetail = () => {
  const { staffId } = useParams();
  const [staff, setStaff] = useState(null);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem('token');
    fetch(`${API_BASE_URL}/getstaffbyid/${staffId}`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch staff');
        return res.json();
      })
      .then(setStaff)
      .catch(err => setError(err.message));
  }, [staffId]);

  const handleUpdate = () => {
    navigate(`/staff/update/${staffId}`);
  };

  const handleDelete = async () => {
    if (!window.confirm('Are you sure you want to delete this staff member?')) return;
    const token = localStorage.getItem('token');
    try {
      const res = await fetch(`${API_BASE_URL}/staff/${staffId}`, {
        method: 'DELETE',
        headers: { 'Authorization': `Bearer ${token}` }
      });
      if (!res.ok) throw new Error('Failed to delete staff');
      navigate(-1);
      } catch (err) {
      setError(err.message);
    }
  };

  if (error) return <div>{error}</div>;
  if (!staff) return <div>Loading...</div>;

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">{staff.username}</h2>
        <div className="space-y-2 mb-6">
          <p><strong>Email:</strong> {staff.email}</p>
          <p><strong>Phone:</strong> {staff.phone}</p>
          <p><strong>Role:</strong> {staff.role}</p>
        </div>
        <button
          onClick={handleUpdate}
          className="bg-yellow-600 hover:bg-yellow-700 text-white font-semibold py-2 px-4 rounded shadow mr-2"
        >
          Update Staff
        </button>
        <button
          onClick={handleDelete}
          className="bg-red-600 hover:bg-red-700 text-white font-semibold py-2 px-4 rounded shadow"
        >
          Delete Staff
        </button>
      </div>
    </div>
  );
};

export default StaffDetail;
