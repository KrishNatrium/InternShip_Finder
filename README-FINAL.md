# 🎯 Internship Finder - Complete System

## 🚀 ONE-CLICK STARTUP

```cmd
RUN-INTERNSHIP-FINDER.bat
```

**That's it!** Just double-click the file or run the command above.

## ✅ What You Get

### **Complete Internship Finder & Organizer:**
- 🔍 **Search & Discovery** - Find internships from multiple sources
- 📊 **Smart Filtering** - Filter by location, remote, company, skills
- 📝 **Application Tracking** - Track where you applied and status
- 👤 **User Profiles** - Student accounts with GitHub/LinkedIn integration
- 🔐 **Secure Authentication** - JWT-based login system
- 📱 **Responsive UI** - Works on desktop and mobile

### **Sample Data Included:**
- **Google** - Software Engineering Intern ($8,000/month)
- **Microsoft** - Data Science Intern ($7,500/month, Remote)
- **Meta** - Frontend Developer Intern ($8,500/month)
- **Amazon** - Backend Engineering Intern ($7,800/month)
- **Spotify** - Mobile App Development Intern ($7,200/month)

## 🎮 How to Use

### **1. Start the System:**
```cmd
RUN-INTERNSHIP-FINDER.bat
```

### **2. Wait 3-4 minutes** for all services to start

### **3. Open your browser:** http://localhost:3000

### **4. Login with:**
- **Admin**: `admin@internshipfinder.com` / `admin123`
- **Student**: `student@example.com` / `student123`

### **5. Start using:**
- Browse internships
- Search by keywords
- Filter by location/remote
- Track your applications
- Update your profile

## 🏗️ System Architecture

### **Microservices:**
- **Eureka Server** (8761) - Service discovery
- **API Gateway** (9080) - Request routing
- **Auth Service** (9081) - User authentication
- **Internship Service** (9083) - Internship data & search
- **Application Service** (9084) - Application tracking
- **Frontend** (3000) - React web application

### **Features:**
- ✅ **Service Discovery** with Eureka
- ✅ **API Gateway** routing
- ✅ **JWT Authentication**
- ✅ **RESTful APIs**
- ✅ **Real-time data**
- ✅ **Responsive design**

## 🛠️ Tech Stack

### **Backend:**
- Spring Boot 3.2.0
- Spring Cloud (Eureka, Gateway)
- Spring Security + JWT
- JPA/Hibernate
- H2 Database
- JSoup (web scraping)

### **Frontend:**
- React 18
- Modern JavaScript (ES6+)
- Responsive CSS
- Axios for API calls

## 📊 API Endpoints

### **Authentication:**
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### **Internships:**
- `GET /api/internships/recent` - Get recent internships
- `GET /api/internships/search?keyword=java` - Search internships
- `GET /api/internships/filter?isRemote=true` - Filter internships

### **Applications:**
- `GET /api/applications/my-applications` - Get user's applications
- `POST /api/applications` - Track new application
- `PUT /api/applications/{id}/status` - Update application status

## 🎯 Perfect For

- **Students** looking for internships
- **Career centers** helping students
- **Anyone** who wants to organize job applications
- **Developers** learning microservices architecture

## 🔧 Customization

The system is designed to be easily extensible:
- Add new scraping sources
- Modify search algorithms
- Customize UI themes
- Add new application statuses
- Integrate with external APIs

## 🎉 Ready to Use!

Your complete internship finder system is ready. Just run the batch file and start discovering opportunities!

**Happy internship hunting! 🚀**