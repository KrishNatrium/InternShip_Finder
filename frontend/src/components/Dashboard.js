import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { internshipAPI, applicationAPI } from '../services/api';

const Dashboard = ({ user }) => {
  const [stats, setStats] = useState({
    totalInternships: 0,
    myApplications: 0,
    recentInternships: []
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      // Fetch recent internships
      const internshipsResponse = await internshipAPI.getActive(0, 5);
      
      // Fetch user applications count
      const applicationsResponse = await applicationAPI.getMyApplications(0, 1);
      
      setStats({
        totalInternships: internshipsResponse.data.totalElements || 0,
        myApplications: applicationsResponse.data.totalElements || 0,
        recentInternships: internshipsResponse.data.content || []
      });
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Loading dashboard...</div>;
  }

  return (
    <div>
      <div className="card">
        <h2>Welcome back, {user.firstName}! 👋</h2>
        <p>Here's your internship tracking overview</p>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '1rem', marginBottom: '2rem' }}>
        <div className="card" style={{ textAlign: 'center', background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', color: 'white' }}>
          <h3 style={{ fontSize: '2rem', marginBottom: '0.5rem' }}>{stats.totalInternships}</h3>
          <p>Available Internships</p>
        </div>
        
        <div className="card" style={{ textAlign: 'center', background: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', color: 'white' }}>
          <h3 style={{ fontSize: '2rem', marginBottom: '0.5rem' }}>{stats.myApplications}</h3>
          <p>My Applications</p>
        </div>
        
        <div className="card" style={{ textAlign: 'center', background: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', color: 'white' }}>
          <h3 style={{ fontSize: '2rem', marginBottom: '0.5rem' }}>5+</h3>
          <p>Source Platforms</p>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '2rem' }}>
        <div className="card">
          <h3 style={{ marginBottom: '1rem' }}>Recent Internships</h3>
          {stats.recentInternships.length > 0 ? (
            <div>
              {stats.recentInternships.map((internship) => (
                <div key={internship.id} style={{ padding: '1rem', border: '1px solid #eee', borderRadius: '5px', marginBottom: '1rem' }}>
                  <h4 className="internship-title">{internship.title}</h4>
                  <p className="internship-company">{internship.company}</p>
                  <div className="internship-details">
                    {internship.location && <span className="internship-tag">{internship.location}</span>}
                    {internship.isRemote && <span className="internship-tag internship-remote">Remote</span>}
                    {internship.isPaid && <span className="internship-tag internship-paid">Paid</span>}
                  </div>
                </div>
              ))}
              <Link to="/search" className="btn">View All Internships</Link>
            </div>
          ) : (
            <div className="empty-state">
              <h4>No internships available yet</h4>
              <p>Our system is currently aggregating internships from various platforms.</p>
              <Link to="/search" className="btn">Check Search Page</Link>
            </div>
          )}
        </div>

        <div className="card">
          <h3 style={{ marginBottom: '1rem' }}>Quick Actions</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <Link to="/search" className="btn">🔍 Search Internships</Link>
            <Link to="/applications" className="btn btn-secondary">📋 Track Applications</Link>
            <Link to="/profile" className="btn btn-secondary">👤 Update Profile</Link>
          </div>
          
          <div style={{ marginTop: '2rem', padding: '1rem', background: '#f8f9fa', borderRadius: '5px' }}>
            <h4 style={{ marginBottom: '0.5rem' }}>💡 Pro Tip</h4>
            <p style={{ fontSize: '0.9rem', color: '#666' }}>
              We aggregate internships from LinkedIn, Indeed, Cuvette, and Unstop. 
              Use our search to find opportunities and track your applications manually.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;