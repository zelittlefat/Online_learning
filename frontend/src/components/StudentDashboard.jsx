import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import MyCourses from './MyCourses';
import MyActivities from './MyActivities';
import Grades from './Grades';
import LearningProgress from './LearningProgress';
import StudentAIAssistant from './StudentAIAssistant';
import axios from 'axios';

const StudentDashboard = () => {
  const { user, logout } = useAuth();
  const [activeModule, setActiveModule] = useState('home');
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (user && activeModule === 'home') {
      fetchDashboardData();
    }
  }, [user, activeModule]);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const token = localStorage.getItem('token');
      const response = await axios.get('http://localhost:8080/api/student/dashboard', {
        headers: { Authorization: `Bearer ${token}` }
      });
      setDashboardData(response.data);
      setError('');
    } catch (error) {
      console.error('获取Dashboard数据失败:', error);
      setError('加载数据失败，请稍后再试');
    } finally {
      setLoading(false);
    }
  };

  const formatTimeAgo = (dateString) => {
    if (!dateString) return '无数据';
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now - date;
    const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));
    
    if (diffHours < 24) {
      return `${diffHours}小时前`;
    } else if (diffDays < 7) {
      return `${diffDays}天前`;
    } else {
      return date.toLocaleDateString();
    }
  };

  const getStatusColor = (status) => {
    switch(status) {
      case 'GRADED': return '#28a745';
      case 'SUBMITTED': return '#ffc107';
      case 'NOT_SUBMITTED': return '#dc3545';
      default: return '#6c757d';
    }
  };

  const getStatusText = (status) => {
    switch(status) {
      case 'GRADED': return '已评分';
      case 'SUBMITTED': return '已提交';
      case 'NOT_SUBMITTED': return '未提交';
      default: return '未知';
    }
  };

  const modules = [
    { 
      id: 'home', 
      name: 'Home', 
      description: 'Learning Overview',
      icon: '🏠'
    },
    { 
      id: 'courses', 
      name: 'My Courses', 
      description: 'View and learn course content',
      icon: '📚',
      badge: '3'
    },
    { 
      id: 'activities', 
      name: 'Activities', 
      description: 'View and complete course activities',
      icon: '🎯',
      badge: '2'
    },
    {
      id: 'grades',
      name: 'Grades',
      description: 'View exam and assignment grades',
      icon: '📊'
    },
    {
      id: 'progress',
      name: 'Learning Progress',
      description: 'Track your learning journey and achievements',
      icon: '📈'
    },
    {
      id: 'calendar',
      name: 'Schedule',
      description: 'View course schedule and important dates',
      icon: '📅'
    },
    { 
      id: 'discussions', 
      name: 'Discussions', 
      description: 'Participate in course discussions',
      icon: '💬'
    },
    { 
      id: 'ai', 
      name: 'AI Assistant', 
      description: 'Intelligent learning guidance and Q&A',
      icon: '🤖'
    },
    { 
      id: 'profile', 
      name: 'Profile', 
      description: 'Manage personal information and settings',
      icon: '👤'
    }
  ];

  const handleLogout = () => {
    logout();
    window.location.href = '/login';
  };

  const renderModuleContent = () => {
    switch(activeModule) {
      case 'home':
        if (loading) {
          return (
            <div className="module-content-area">
              <div className="content-header">
                <h2>📚 学习概览</h2>
                <p>正在加载数据...</p>
              </div>
              <div className="loading-spinner">Loading...</div>
            </div>
          );
        }
        
        if (error) {
          return (
            <div className="module-content-area">
              <div className="content-header">
                <h2>📚 学习概览</h2>
                <p>{error}</p>
              </div>
              <button onClick={fetchDashboardData} className="btn-primary">重新加载</button>
            </div>
          );
        }
        
        return (
          <div className="module-content-area">
            <div className="content-header">
              <h2>📚 学习概览</h2>
              <p>欢迎回来，{user?.fullName || user?.username}！查看您的学习进度和最新更新。</p>
            </div>
            
            <div className="dashboard-stats">
              <div className="stat-item">
                <div className="stat-icon">📚</div>
                <div className="stat-info">
                  <h3>{dashboardData?.totalCourses || 0}</h3>
                  <p>在修课程</p>
                </div>
              </div>
              <div className="stat-item">
                <div className="stat-icon">🎯</div>
                <div className="stat-info">
                  <h3>{dashboardData?.pendingActivities || 0}</h3>
                  <p>待完成任务</p>
                </div>
              </div>
              <div className="stat-item">
                <div className="stat-icon">📊</div>
                <div className="stat-info">
                  <h3>{dashboardData?.averageGrade || 0}%</h3>
                  <p>平均成绩</p>
                </div>
              </div>
              <div className="stat-item">
                <div className="stat-icon">✅</div>
                <div className="stat-info">
                  <h3>{dashboardData?.completedActivities || 0}</h3>
                  <p>已完成任务</p>
                </div>
              </div>
            </div>

            <div className="quick-actions">
              <h3>📋 最近活动</h3>
              <div className="activity-feed">
                {dashboardData?.recentActivities?.length === 0 ? (
                  <div className="empty-activity">
                    <p>暂无最近活动</p>
                  </div>
                ) : (
                  dashboardData?.recentActivities?.map((activity, index) => (
                    <div key={activity.id || index} className="activity-item">
                      <div className="activity-icon">
                        {activity.activityType === 'ASSIGNMENT' ? '📝' :
                         activity.activityType === 'QUIZ' ? '🧠' :
                         activity.activityType === 'EXAM' ? '📋' : '🎯'}
                      </div>
                      <div className="activity-content">
                        <h4>{activity.title}</h4>
                        <p>
                          {activity.courseName} | 
                          <span style={{color: getStatusColor(activity.status)}}>
                            {getStatusText(activity.status)}
                          </span>
                          {activity.score && ` | ${activity.score}分`}
                          {activity.dueDate && ` | 截止: ${formatTimeAgo(activity.dueDate)}`}
                        </p>
                      </div>
                      <div className="activity-action">
                        <button 
                          className={activity.status === 'NOT_SUBMITTED' ? 'btn-primary' : 'btn-secondary'}
                          onClick={() => setActiveModule('activities')}
                        >
                          {activity.status === 'NOT_SUBMITTED' ? '开始任务' : '查看详情'}
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>

            <div className="upcoming-events">
              <h3>📅 即将到期</h3>
              <div className="events-list">
                {dashboardData?.upcomingDeadlines?.length === 0 ? (
                  <div className="event-item">
                    <div className="event-details">
                      <h4>暂无即将到期的任务</h4>
                      <p>保持良好的学习进度！</p>
                    </div>
                  </div>
                ) : (
                  dashboardData?.upcomingDeadlines?.map((deadline, index) => (
                    <div key={deadline.id || index} className="event-item">
                      <div className="event-time">
                        <span className="time">
                          {new Date(deadline.dueDate).toLocaleDateString()}
                        </span>
                        <span className="date">即将到期</span>
                      </div>
                      <div className="event-details">
                        <h4>{deadline.title}</h4>
                        <p>{deadline.courseName}</p>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        );

      case 'courses':
        return <MyCourses user={user} />;

      case 'activities':
        return <MyActivities user={user} />;

      case 'grades':
        return <Grades />;

      case 'progress':
        return <LearningProgress user={user} />;

      case 'ai':
        return <StudentAIAssistant user={user} />;

      default:
        return (
          <div className="module-content-area">
            <div className="content-header">
              <h2>{modules.find(m => m.id === activeModule)?.icon} {modules.find(m => m.id === activeModule)?.name}</h2>
              <p>{modules.find(m => m.id === activeModule)?.description}</p>
            </div>
            <div className="placeholder-content">
              <div className="placeholder-icon">{modules.find(m => m.id === activeModule)?.icon}</div>
              <h3>Feature Under Development</h3>
              <p>This module is currently under development. Stay tuned...</p>
            </div>
          </div>
        );
    }
  };

  return (
    <div className="blackboard-dashboard">
      {/* Top Navigation Bar */}
      <header className="top-header">
        <div className="header-left">
          <div className="logo">🎓</div>
          <h1>PolyU Learning Hub</h1>
        </div>
        <div className="header-right">
          <div className="search-container">
            <input type="text" placeholder="Search courses, assignments..." />
            <span className="search-icon">🔍</span>
          </div>
          <div className="user-menu">
            <div className="notifications">
              <span className="notification-icon">🔔</span>
              <span className="notification-count">3</span>
            </div>
            <div className="user-profile">
              <img src={`https://ui-avatars.com/api/?name=${user?.fullName || user?.username}&background=667eea&color=fff`} alt="User" />
              <span className="user-name">{user?.fullName || user?.username}</span>
              <button className="logout-button" onClick={handleLogout}>Logout</button>
            </div>
          </div>
        </div>
      </header>

      <div className="dashboard-container">
        {/* Left Sidebar */}
        <aside className="left-sidebar">
          <nav className="navigation-menu">
            {modules.map(module => (
              <div 
                key={module.id}
                className={`nav-item ${activeModule === module.id ? 'active' : ''}`}
                onClick={() => setActiveModule(module.id)}
              >
                <span className="nav-icon">{module.icon}</span>
                <span className="nav-text">{module.name}</span>
                {module.badge && <span className="nav-badge">{module.badge}</span>}
              </div>
            ))}
          </nav>
        </aside>

        {/* Main Content Area */}
        <main className="main-content-area">
          {renderModuleContent()}
        </main>
      </div>
    </div>
  );
};

export default StudentDashboard;