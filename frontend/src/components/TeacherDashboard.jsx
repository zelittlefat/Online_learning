import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useAuth } from '../context/AuthContext';
import CourseManagement from './CourseManagement';
import ActivityManagement from './ActivityManagement';
import StudentManagement from './StudentManagement';
import GradingWorkbench from './GradingWorkbench';
import ChapterManagement from './ChapterManagement';
import TeacherAIAssistant from './TeacherAIAssistant';

const TeacherDashboard = () => {
  const { user, logout } = useAuth();
  const [activeModule, setActiveModule] = useState('home');
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const modules = [
    { 
      id: 'home', 
      name: 'Teacher Dashboard', 
      description: 'Teacher work overview',
      icon: '🏠'
    },
    {
      id: 'courses',
      name: 'Course Management',
      description: 'Create and manage course content',
      icon: '📚',
      badge: '5'
    },
    {
      id: 'chapters',
      name: 'Chapter Management',
      description: 'Organize course content into chapters',
      icon: '📖'
    },
    {
      id: 'activities',
      name: 'Activity Management',
      description: 'Create and manage course activities',
      icon: '🎯',
      badge: '12'
    },
    {
      id: 'students',
      name: 'Student Management',
      description: 'View and manage student information',
      icon: '👥'
    },
    {
      id: 'grading',
      name: 'Grading Workbench',
      description: 'Grade student submissions and manage feedback',
      icon: '📝'
    },
    {
      id: 'analytics',
      name: 'Teaching Analytics',
      description: 'View teaching data and student performance',
      icon: '📊'
    },
    { 
      id: 'calendar', 
      name: 'Teaching Schedule', 
      description: 'Manage course schedules and important events',
      icon: '📅'
    },
    { 
      id: 'ai', 
      name: 'AI Teaching Assistant', 
      description: 'Intelligent teaching assistance tools',
      icon: '🤖'
    },
    { 
      id: 'profile', 
      name: 'Profile Center', 
      description: 'Manage personal information and settings',
      icon: '👤'
    }
  ];

  useEffect(() => {
    if (user && activeModule === 'home') {
      fetchDashboardData();
    }
  }, [user, activeModule]);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const token = localStorage.getItem('token');
      const response = await axios.get('http://localhost:8080/api/teacher/dashboard', {
        headers: { Authorization: `Bearer ${token}` }
      });
      setDashboardData(response.data);
      setError('');
    } catch (error) {
      console.error('获取教师Dashboard数据失败:', error);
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
      case 'DRAFT': return '#6c757d';
      default: return '#dc3545';
    }
  };

  const getStatusText = (status) => {
    switch(status) {
      case 'GRADED': return '已评分';
      case 'SUBMITTED': return '待评分';
      case 'DRAFT': return '草稿';
      default: return '未知';
    }
  };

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
                <h2>👨‍🏫 教师中心</h2>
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
                <h2>👨‍🏫 教师中心</h2>
                <p>{error}</p>
              </div>
              <button onClick={fetchDashboardData} className="btn-primary">重新加载</button>
            </div>
          );
        }
        
        return (
          <div className="module-content-area">
            <div className="content-header">
              <h2>👨‍🏫 教师中心</h2>
              <p>欢迎回来，{user?.fullName || user?.username}！管理您的课程和学生。</p>
            </div>
            
            <div className="dashboard-stats">
              <div className="stat-item">
                <div className="stat-icon">📚</div>
                <div className="stat-info">
                  <h3>{dashboardData?.totalCourses || 0}</h3>
                  <p>活跃课程</p>
                </div>
              </div>
              <div className="stat-item">
                <div className="stat-icon">👥</div>
                <div className="stat-info">
                  <h3>{dashboardData?.totalStudents || 0}</h3>
                  <p>学生总数</p>
                </div>
              </div>
              <div className="stat-item">
                <div className="stat-icon">🎯</div>
                <div className="stat-info">
                  <h3>{dashboardData?.pendingGrading || 0}</h3>
                  <p>待批改</p>
                </div>
              </div>
              <div className="stat-item">
                <div className="stat-icon">📈</div>
                <div className="stat-info">
                  <h3>{dashboardData?.totalActivities || 0}</h3>
                  <p>总活动数</p>
                </div>
              </div>
            </div>

            <div className="quick-actions">
              <h3>📋 最近提交</h3>
              <div className="activity-feed">
                {!dashboardData?.recentSubmissions || dashboardData.recentSubmissions.length === 0 ? (
                  <div className="empty-activity">
                    <p>暂无最近提交</p>
                  </div>
                ) : (
                  dashboardData.recentSubmissions.slice(0, 5).map((submission, index) => (
                    <div key={submission.id || index} className="activity-item">
                      <div className="activity-icon">
                        {submission.status === 'SUBMITTED' ? '🎯' :
                         submission.status === 'GRADED' ? '✅' : '🔄'}
                      </div>
                      <div className="activity-content">
                        <h4>学生 #{submission.studentId} - 活动 #{submission.activityId}</h4>
                        <p>
                          <span style={{color: getStatusColor(submission.status)}}>
                            {getStatusText(submission.status)}
                          </span>
                          {submission.score !== null && submission.score !== undefined
                            ? ` | 分数: ${submission.score} 分 | `
                            : ' | '}
                          {formatTimeAgo(submission.submittedAt)}
                        </p>
                      </div>
                      <div className="activity-action">
                        <button
                          className="btn-primary"
                          onClick={() => setActiveModule('grading')}
                        >
                          {submission.status === 'SUBMITTED' ? '现在评分' : '查看'}
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>

            <div className="upcoming-events">
              <h3>📅 即将到期活动</h3>
              <div className="events-list">
                {!dashboardData?.upcomingActivities || dashboardData.upcomingActivities.length === 0 ? (
                  <div className="event-item">
                    <div className="event-details">
                      <h4>暂无即将到期的活动</h4>
                      <p>所有任务都在正轨上！</p>
                    </div>
                  </div>
                ) : (
                  dashboardData.upcomingActivities.slice(0, 3).map((activity, index) => (
                    <div key={activity.id || index} className="event-item">
                      <div className="event-time">
                        <span className="time">
                          {new Date(activity.dueDate).toLocaleDateString()}
                        </span>
                        <span className="date">即将到期</span>
                      </div>
                      <div className="event-details">
                        <h4>{activity.title}</h4>
                        <p>{activity.activityType} | 需要学生完成</p>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        );

      case 'courses':
        return <CourseManagement user={user} />;

      case 'chapters':
        return <ChapterManagement user={user} />;

      case 'activities':
        return <ActivityManagement user={user} />;

      case 'students':
        return <StudentManagement />;

      case 'grading':
        return <GradingWorkbench user={user} />;

      case 'ai':
        return <TeacherAIAssistant user={user} />;

      default:
        return (
          <div className="module-content-area">
            <div className="content-header">
              <h2>{modules.find(m => m.id === activeModule)?.icon} {modules.find(m => m.id === activeModule)?.name}</h2>
              <p>{modules.find(m => m.id === activeModule)?.description}</p>
            </div>
            <div className="placeholder-content">
              <div className="placeholder-icon">{modules.find(m => m.id === activeModule)?.icon}</div>
              <h3>Under Development</h3>
              <p>Detailed features for this module are under development, stay tuned...</p>
            </div>
          </div>
        );
    }
  };

  return (
    <div className="blackboard-dashboard">
      {/* Top navigation bar */}
      <header className="top-header">
        <div className="header-left">
          <div className="logo">👨‍🏫</div>
          <h1>PolyU Teaching Hub</h1>
        </div>
        <div className="header-right">
          <div className="search-container">
            <input type="text" placeholder="Search courses, students..." />
            <span className="search-icon">🔍</span>
          </div>
          <div className="user-menu">
            <div className="notifications">
              <span className="notification-icon">🔔</span>
              <span className="notification-count">5</span>
            </div>
            <div className="user-profile">
              <img src={`https://ui-avatars.com/api/?name=${user?.fullName || user?.username}&background=764ba2&color=fff`} alt="User" />
              <span className="user-name">{user?.fullName || user?.username}</span>
              <button className="logout-button" onClick={handleLogout}>Logout</button>
            </div>
          </div>
        </div>
      </header>

      <div className="dashboard-container">
        {/* Left sidebar */}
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

        {/* Main content area */}
        <main className="main-content-area">
          {renderModuleContent()}
        </main>
      </div>
    </div>
  );
};

export default TeacherDashboard;