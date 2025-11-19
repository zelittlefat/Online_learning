import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './StudentManagement.css';

const StudentManagement = () => {
    const [students, setStudents] = useState([]);
    const [courses, setCourses] = useState([]);
    const [selectedCourseId, setSelectedCourseId] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [searchTerm, setSearchTerm] = useState('');

    // 获取课程列表
    useEffect(() => {
        fetchCourses();
    }, []);

    const fetchCourses = async () => {
        try {
            const token = localStorage.getItem('token');
            const response = await axios.get('/api/teacher/courses', {
                headers: { Authorization: `Bearer ${token}` }
            });
            
            if (response.data.success) {
                setCourses(response.data.data);
            }
        } catch (error) {
            console.error('获取课程失败:', error);
            setError('获取课程失败');
        }
    };

    // 获取学生列表
    const fetchStudents = async (courseId = '') => {
        setLoading(true);
        setError('');
        
        try {
            const token = localStorage.getItem('token');
            let url = '/api/teacher/students';
            if (courseId) {
                url += `?courseId=${courseId}`;
            }
            
            const response = await axios.get(url, {
                headers: { Authorization: `Bearer ${token}` }
            });
            
            if (response.data.success) {
                setStudents(response.data.data || []);
            } else {
                setError(response.data.message || '获取学生数据失败');
            }
        } catch (error) {
            console.error('获取学生失败:', error);
            setError('网络错误，请重试');
        } finally {
            setLoading(false);
        }
    };

    // 课程选择变化
    const handleCourseChange = (e) => {
        const courseId = e.target.value;
        setSelectedCourseId(courseId);
        fetchStudents(courseId);
    };

    // 搜索筛选
    const getFilteredStudents = () => {
        if (!searchTerm) return students;
        
        const term = searchTerm.toLowerCase();
        return students.filter(student => 
            student.fullName?.toLowerCase().includes(term) ||
            student.username?.toLowerCase().includes(term) ||
            student.email?.toLowerCase().includes(term)
        );
    };

    // 初始加载所有学生
    useEffect(() => {
        fetchStudents();
    }, []);

    const filteredStudents = getFilteredStudents();

    return (
        <div className="student-management">
            <div className="page-header">
                <h2>学生管理</h2>
                <p>查看和管理选修课程的学生信息</p>
            </div>

            {error && (
                <div className="error-message">
                    {error}
                </div>
            )}

            {/* 筛选工具栏 */}
            <div className="filter-toolbar">
                <div className="filter-group">
                    <label>选择课程：</label>
                    <select 
                        value={selectedCourseId} 
                        onChange={handleCourseChange}
                        className="course-select"
                    >
                        <option value="">所有课程</option>
                        {courses.map(course => (
                            <option key={course.id} value={course.id}>
                                {course.title}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="filter-group">
                    <label>搜索学生：</label>
                    <input
                        type="text"
                        placeholder="输入学生姓名、用户名或邮箱..."
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                        className="search-input"
                    />
                </div>

                <button onClick={() => fetchStudents(selectedCourseId)} className="refresh-btn">
                    刷新
                </button>
            </div>

            {/* 学生统计 */}
            <div className="stats-summary">
                <div className="stat-item">
                    <span className="stat-number">{filteredStudents.length}</span>
                    <span className="stat-label">
                        {searchTerm ? '筛选结果' : '学生总数'}
                    </span>
                </div>
                {selectedCourseId && (
                    <div className="stat-item">
                        <span className="stat-number">
                            {courses.find(c => c.id == selectedCourseId)?.title || '未知课程'}
                        </span>
                        <span className="stat-label">当前课程</span>
                    </div>
                )}
            </div>

            {loading && (
                <div className="loading-container">
                    <div className="loading-spinner"></div>
                    <p>正在加载学生数据...</p>
                </div>
            )}

            {/* 学生列表 */}
            <div className="students-container">
                {filteredStudents.length === 0 && !loading ? (
                    <div className="empty-state">
                        <h3>
                            {students.length === 0 ? '暂无学生数据' : '暂无匹配的学生'}
                        </h3>
                        <p>
                            {students.length === 0 
                                ? '当前没有学生选修您的课程' 
                                : '请调整筛选条件或搜索关键词'
                            }
                        </p>
                    </div>
                ) : (
                    <div className="students-grid">
                        {filteredStudents.map(student => (
                            <div key={student.id} className="student-card">
                                <div className="student-avatar">
                                    <div className="avatar-placeholder">
                                        {student.fullName ? student.fullName.charAt(0) : 
                                         student.username ? student.username.charAt(0) : 'S'}
                                    </div>
                                </div>
                                
                                <div className="student-info">
                                    <h3 className="student-name">
                                        {student.fullName || student.username || '未知姓名'}
                                    </h3>
                                    
                                    <div className="student-details">
                                        <div className="detail-item">
                                            <span className="label">用户名:</span>
                                            <span className="value">{student.username || 'N/A'}</span>
                                        </div>
                                        
                                        <div className="detail-item">
                                            <span className="label">邮箱:</span>
                                            <span className="value">{student.email || 'N/A'}</span>
                                        </div>
                                        
                                        {student.courseName && (
                                            <div className="detail-item">
                                                <span className="label">所在课程:</span>
                                                <span className="value">{student.courseName}</span>
                                            </div>
                                        )}
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
};

export default StudentManagement;