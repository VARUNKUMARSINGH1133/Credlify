import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import UserNavbar from '../../component/UserNavbar';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const StaffList = () => {
  const { ownerId } = useParams();
  const [staffList, setStaffList] = useState([]);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem('token');
    fetch(`${API_BASE_URL}/get-all-staff/${ownerId}`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch staff');
        return res.json();
      })
      .then(setStaffList)
      .catch(err => setError(err.message));
  }, [ownerId]);

  const handleStaffClick = (staffId) => {
    navigate(`/staff/detail/${staffId}`);
  };

  const handleAddStaff = () => {
    navigate(`/staff/add/${ownerId}`);
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">My Staff</h2>
        <button
          onClick={handleAddStaff}
          className="bg-green-600 hover:bg-green-700 text-white font-semibold py-2 px-4 rounded shadow mb-4"
        >
          Add Staff
        </button>
        {error && <div className="text-red-600 mb-4">{error}</div>}
        <ul className="space-y-3">
          {staffList.length > 0 ? (
            staffList.map(staff => (
              <li
                key={staff.id}
                className="bg-gray-50 rounded px-3 py-2 shadow-sm cursor-pointer hover:bg-blue-50"
                onClick={() => handleStaffClick(staff.id)}
              >
                <span className="font-semibold">{staff.username}</span>
                <span className="text-gray-500 ml-2">(ID: {staff.id})</span>
                <span className="text-gray-500 ml-2">{staff.role}</span>
              </li>
            ))
          ) : (
            <li className="text-gray-500">No staff found.</li>
          )}
        </ul>
      </div>
    </div>
  );
};

export default StaffList;
