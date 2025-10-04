import React, { useState } from 'react';

const Profile = ({ user, setUser }) => {
  const [formData, setFormData] = useState({
    firstName: user.firstName || '',
    lastName: user.lastName || '',
    email: user.email || '',
    githubUrl: user.githubUrl || '',
    linkedinUrl: user.linkedinUrl || '',
    portfolioUrl: user.portfolioUrl || '',
    bio: user.bio || ''
  });
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage('');

    try {
      // This would normally call the API to update the profile
      console.log('Updating profile:', formData);
      
      // Simulate API call
      setTimeout(() => {
        const updatedUser = { ...user, ...formData };
        setUser(updatedUser);
        localStorage.setItem('user', JSON.stringify(updatedUser));
        setMessage('Profile updated successfully!');
        setLoading(false);
      }, 1000);
    } catch (error) {
      setMessage('Error updating profile');
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="card">
        <h2>My Profile</h2>
        <p>Update your profile information and social links</p>
      </div>

      <div className="card">
        {message && (
          <div className={`alert ${message.includes('Error') ? 'alert-error' : 'alert-success'}`}>
            {message}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>First Name</label>
              <input
                type="text"
                name="firstName"
                value={formData.firstName}
                onChange={handleChange}
                required
              />
            </div>
            
            <div className="form-group">
              <label>Last Name</label>
              <input
                type="text"
                name="lastName"
                value={formData.lastName}
                onChange={handleChange}
                required
              />
            </div>
          </div>
          
          <div className="form-group">
            <label>Email</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              required
              disabled
              style={{ background: '#f8f9fa', cursor: 'not-allowed' }}
            />
            <small style={{ color: '#666' }}>Email cannot be changed</small>
          </div>
          
          <div className="form-group">
            <label>GitHub URL</label>
            <input
              type="url"
              name="githubUrl"
              value={formData.githubUrl}
              onChange={handleChange}
              placeholder="https://github.com/yourusername"
            />
          </div>
          
          <div className="form-group">
            <label>LinkedIn URL</label>
            <input
              type="url"
              name="linkedinUrl"
              value={formData.linkedinUrl}
              onChange={handleChange}
              placeholder="https://linkedin.com/in/yourusername"
            />
          </div>
          
          <div className="form-group">
            <label>Portfolio URL</label>
            <input
              type="url"
              name="portfolioUrl"
              value={formData.portfolioUrl}
              onChange={handleChange}
              placeholder="https://yourportfolio.com"
            />
          </div>
          
          <div className="form-group">
            <label>Bio</label>
            <textarea
              name="bio"
              value={formData.bio}
              onChange={handleChange}
              rows="4"
              placeholder="Tell us about yourself, your skills, and interests..."
            />
          </div>
          
          <button type="submit" className="btn" disabled={loading}>
            {loading ? 'Updating...' : 'Update Profile'}
          </button>
        </form>
      </div>

      <div className="card">
        <h3>Account Information</h3>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
          <div>
            <strong>Role:</strong> {user.role}
          </div>
          <div>
            <strong>Member Since:</strong> {new Date(user.createdAt).toLocaleDateString()}
          </div>
          <div>
            <strong>Karma Points:</strong> {user.karmaPoints || 0}
          </div>
          <div>
            <strong>Verified:</strong> {user.isVerified ? '✅ Yes' : '❌ No'}
          </div>
        </div>
      </div>

      {(formData.githubUrl || formData.linkedinUrl || formData.portfolioUrl) && (
        <div className="card">
          <h3>Your Links</h3>
          <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
            {formData.githubUrl && (
              <a href={formData.githubUrl} target="_blank" rel="noopener noreferrer" className="btn btn-secondary">
                GitHub Profile
              </a>
            )}
            {formData.linkedinUrl && (
              <a href={formData.linkedinUrl} target="_blank" rel="noopener noreferrer" className="btn btn-secondary">
                LinkedIn Profile
              </a>
            )}
            {formData.portfolioUrl && (
              <a href={formData.portfolioUrl} target="_blank" rel="noopener noreferrer" className="btn btn-secondary">
                Portfolio
              </a>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default Profile;