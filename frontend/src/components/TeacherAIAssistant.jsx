import React, { useState, useEffect } from 'react';
import '../ai-assistant.css';

const TeacherAIAssistant = ({ user }) => {
  const [activeFeature, setActiveFeature] = useState(null);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [formData, setFormData] = useState({});
  const [aiStatus, setAiStatus] = useState('checking');

  const API_BASE_URL = 'http://localhost:8080/api/ai';

  // AI功能列表
  const aiFeatures = [
    {
      id: 'autograde',
      title: '📝 自动批改作业',
      description: 'AI智能评分，提供详细反馈和改进建议',
      endpoint: '/teacher/auto-grade'
    },
    {
      id: 'questions',
      title: '📋 试题生成器',
      description: '根据教学要求自动生成各类型题目',
      endpoint: '/teacher/generate-questions'
    },
    {
      id: 'advice',
      title: '💡 教学建议',
      description: '基于学生表现优化教学策略和方法',
      endpoint: '/teacher/teaching-advice'
    },
    {
      id: 'syllabus',
      title: '📚 课程大纲生成',
      description: '智能设计结构化教学计划和安排',
      endpoint: '/teacher/course-syllabus'
    },
    {
      id: 'analysis',
      title: '📊 学情分析报告',
      description: '深度分析班级学习状况和趋势',
      endpoint: '/teacher/student-analysis'
    }
  ];

  // 检查AI服务状态
  useEffect(() => {
    checkAIStatus();
  }, []);

  const checkAIStatus = async () => {
    try {
      const token = localStorage.getItem('token');
      const headers = {};
      if (token) {
        headers['Authorization'] = `Bearer ${token}`;
      }
      
      const response = await fetch(`${API_BASE_URL}/status`, { headers });
      const data = await response.json();
      setAiStatus(data.success ? 'online' : 'offline');
    } catch (error) {
      setAiStatus('offline');
    }
  };

  const handleInputChange = (field, value) => {
    setFormData(prev => ({
      ...prev,
      [field]: value
    }));
  };

  const submitAIRequest = async (feature) => {
    setLoading(true);
    setResult(null);

    try {
      let requestBody = '';
      let endpoint = `${API_BASE_URL}${feature.endpoint}`;
      let method = 'POST';
      let headers = { 'Content-Type': 'application/x-www-form-urlencoded' };

      switch (feature.id) {
        case 'autograde':
          requestBody = new URLSearchParams({
            answer: formData.studentAnswer || '',
            correctAnswer: formData.correctAnswer || '',
            rubric: formData.rubric || ''
          }).toString();
          break;
        
        case 'questions':
          requestBody = new URLSearchParams({
            subject: formData.subject || '',
            difficulty: formData.difficulty || '',
            questionType: formData.questionType || '',
            count: formData.count || '5'
          }).toString();
          break;
        
        case 'advice':
          headers = { 'Content-Type': 'application/json' };
          const studentPerformance = {
            courseName: formData.courseName || '',
            performanceDescription: formData.performance || ''
          };
          endpoint += `?courseId=1&teachingGoals=${encodeURIComponent(formData.teachingGoals || '')}`;
          requestBody = JSON.stringify(studentPerformance);
          break;
        
        case 'syllabus':
          requestBody = new URLSearchParams({
            courseName: formData.courseName || '',
            duration: formData.duration || '',
            targetAudience: formData.targetAudience || '',
            learningObjectives: formData.learningObjectives || ''
          }).toString();
          break;
        
        case 'analysis':
          requestBody = new URLSearchParams({
            courseId: formData.courseId || '1',
            timeRange: formData.timeRange || ''
          }).toString();
          break;
      }

      // 添加JWT token到headers
      const token = localStorage.getItem('token');
      if (token) {
        headers['Authorization'] = `Bearer ${token}`;
      }

      const response = await fetch(endpoint, {
        method,
        headers,
        body: requestBody
      });

      const data = await response.json();
      setResult(data);
    } catch (error) {
      setResult({
        success: false,
        message: `请求失败: ${error.message}`
      });
    } finally {
      setLoading(false);
    }
  };

  const renderFeatureForm = (feature) => {
    switch (feature.id) {
      case 'autograde':
        return (
          <div className="ai-form">
            <div className="form-group">
              <label>评分标准：</label>
              <textarea
                placeholder="请输入评分标准，例如：满分100分，内容准确性40分，逻辑性30分，表达清晰度30分..."
                value={formData.rubric || ''}
                onChange={(e) => handleInputChange('rubric', e.target.value)}
                rows="3"
              />
            </div>
            <div className="form-group">
              <label>标准答案：</label>
              <textarea
                placeholder="请输入标准答案或参考答案..."
                value={formData.correctAnswer || ''}
                onChange={(e) => handleInputChange('correctAnswer', e.target.value)}
                rows="3"
              />
            </div>
            <div className="form-group">
              <label>学生答案：</label>
              <textarea
                placeholder="请粘贴学生的答案..."
                value={formData.studentAnswer || ''}
                onChange={(e) => handleInputChange('studentAnswer', e.target.value)}
                rows="5"
              />
            </div>
          </div>
        );

      case 'questions':
        return (
          <div className="ai-form">
            <div className="form-row">
              <div className="form-group">
                <label>科目：</label>
                <select
                  value={formData.subject || ''}
                  onChange={(e) => handleInputChange('subject', e.target.value)}
                >
                  <option value="">选择科目</option>
                  <option value="数学">数学</option>
                  <option value="语文">语文</option>
                  <option value="英语">英语</option>
                  <option value="物理">物理</option>
                  <option value="化学">化学</option>
                  <option value="计算机">计算机</option>
                </select>
              </div>
              <div className="form-group">
                <label>难度等级：</label>
                <select
                  value={formData.difficulty || ''}
                  onChange={(e) => handleInputChange('difficulty', e.target.value)}
                >
                  <option value="">选择难度</option>
                  <option value="简单">简单</option>
                  <option value="中等">中等</option>
                  <option value="较难">较难</option>
                  <option value="困难">困难</option>
                </select>
              </div>
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>题目类型：</label>
                <select
                  value={formData.questionType || ''}
                  onChange={(e) => handleInputChange('questionType', e.target.value)}
                >
                  <option value="">选择题型</option>
                  <option value="选择题">选择题</option>
                  <option value="填空题">填空题</option>
                  <option value="简答题">简答题</option>
                  <option value="计算题">计算题</option>
                  <option value="论述题">论述题</option>
                </select>
              </div>
              <div className="form-group">
                <label>题目数量：</label>
                <input
                  type="number"
                  placeholder="1-20"
                  min="1"
                  max="20"
                  value={formData.count || ''}
                  onChange={(e) => handleInputChange('count', e.target.value)}
                />
              </div>
            </div>
          </div>
        );

      case 'advice':
        return (
          <div className="ai-form">
            <div className="form-group">
              <label>课程名称：</label>
              <input
                type="text"
                placeholder="请输入课程名称..."
                value={formData.courseName || ''}
                onChange={(e) => handleInputChange('courseName', e.target.value)}
              />
            </div>
            <div className="form-group">
              <label>教学目标：</label>
              <textarea
                placeholder="请描述本课程或章节的教学目标..."
                value={formData.teachingGoals || ''}
                onChange={(e) => handleInputChange('teachingGoals', e.target.value)}
                rows="2"
              />
            </div>
            <div className="form-group">
              <label>学生表现描述：</label>
              <textarea
                placeholder="请描述学生目前的学习表现，包括优势和不足..."
                value={formData.performance || ''}
                onChange={(e) => handleInputChange('performance', e.target.value)}
                rows="4"
              />
            </div>
          </div>
        );

      case 'syllabus':
        return (
          <div className="ai-form">
            <div className="form-row">
              <div className="form-group">
                <label>课程名称：</label>
                <input
                  type="text"
                  placeholder="例如：高等数学、英语写作等..."
                  value={formData.courseName || ''}
                  onChange={(e) => handleInputChange('courseName', e.target.value)}
                />
              </div>
              <div className="form-group">
                <label>课程时长：</label>
                <input
                  type="text"
                  placeholder="例如：16周、32学时等..."
                  value={formData.duration || ''}
                  onChange={(e) => handleInputChange('duration', e.target.value)}
                />
              </div>
            </div>
            <div className="form-group">
              <label>目标学生：</label>
              <input
                type="text"
                placeholder="例如：大一学生、初学者、有一定基础的学员等..."
                value={formData.targetAudience || ''}
                onChange={(e) => handleInputChange('targetAudience', e.target.value)}
              />
            </div>
            <div className="form-group">
              <label>学习目标：</label>
              <textarea
                placeholder="请详细描述学生完成本课程后应该掌握的知识和技能..."
                value={formData.learningObjectives || ''}
                onChange={(e) => handleInputChange('learningObjectives', e.target.value)}
                rows="4"
              />
            </div>
          </div>
        );

      case 'analysis':
        return (
          <div className="ai-form">
            <div className="form-row">
              <div className="form-group">
                <label>课程ID：</label>
                <input
                  type="number"
                  placeholder="请输入课程编号..."
                  value={formData.courseId || ''}
                  onChange={(e) => handleInputChange('courseId', e.target.value)}
                />
              </div>
              <div className="form-group">
                <label>分析时间范围：</label>
                <select
                  value={formData.timeRange || ''}
                  onChange={(e) => handleInputChange('timeRange', e.target.value)}
                >
                  <option value="">选择时间范围</option>
                  <option value="最近一周">最近一周</option>
                  <option value="最近一个月">最近一个月</option>
                  <option value="本学期">本学期</option>
                  <option value="最近三个月">最近三个月</option>
                </select>
              </div>
            </div>
          </div>
        );

      default:
        return null;
    }
  };

  const renderResult = () => {
    if (!result) return null;

    if (!result.success) {
      return (
        <div className="ai-result error">
          <h4>❌ 请求失败</h4>
          <p>{result.message}</p>
        </div>
      );
    }

    return (
      <div className="ai-result success">
        <h4>✅ AI分析结果</h4>
        <div className="result-content">
          {result.score && (
            <div className="score-display">
              <h5>🎯 评分结果</h5>
              <div className="score-number">{result.score} / {result.maxScore}</div>
              <div className="grade-level">{result.gradeLevel}</div>
            </div>
          )}
          {result.feedback && (
            <div className="result-section">
              <h5>💬 详细反馈：</h5>
              <p>{result.feedback}</p>
            </div>
          )}
          {result.questions && (
            <div className="result-section">
              <h5>📋 生成的试题：</h5>
              <pre className="questions-display">{result.questions}</pre>
            </div>
          )}
          {result.advice && (
            <div className="result-section">
              <h5>💡 教学建议：</h5>
              <p>{result.advice}</p>
            </div>
          )}
          {result.syllabus && (
            <div className="result-section">
              <h5>📚 课程大纲：</h5>
              <pre className="syllabus-display">{result.syllabus}</pre>
            </div>
          )}
          {result.overallPerformance && (
            <div className="result-section">
              <h5>📊 整体表现分析：</h5>
              <p>{result.overallPerformance}</p>
            </div>
          )}
          {result.specificSuggestions && result.specificSuggestions.length > 0 && (
            <div className="result-section">
              <h5>🎯 具体建议：</h5>
              <ul>
                {result.specificSuggestions.map((suggestion, index) => (
                  <li key={index}>{suggestion}</li>
                ))}
              </ul>
            </div>
          )}
          {result.interventionStrategies && result.interventionStrategies.length > 0 && (
            <div className="result-section">
              <h5>🔧 干预策略：</h5>
              <ul>
                {result.interventionStrategies.map((strategy, index) => (
                  <li key={index}>{strategy}</li>
                ))}
              </ul>
            </div>
          )}
          {result.weeklyTopics && result.weeklyTopics.length > 0 && (
            <div className="result-section">
              <h5>📅 周次安排：</h5>
              <ul>
                {result.weeklyTopics.map((topic, index) => (
                  <li key={index}>{topic}</li>
                ))}
              </ul>
            </div>
          )}
          {result.improvementAreas && result.improvementAreas.length > 0 && (
            <div className="result-section">
              <h5>🔍 改进领域：</h5>
              <ul>
                {result.improvementAreas.map((area, index) => (
                  <li key={index}>{area}</li>
                ))}
              </ul>
            </div>
          )}
        </div>
      </div>
    );
  };

  return (
    <div className="ai-assistant-container">
      <div className="ai-header">
        <h2>🤖 AI教学助手</h2>
        <p>智能化教学工具，提升教学效率和质量</p>
        <div className={`ai-status ${aiStatus}`}>
          <span className="status-indicator"></span>
          AI服务状态: {aiStatus === 'online' ? '🟢 正常' : '🔴 离线'}
        </div>
      </div>

      {!activeFeature ? (
        <div className="ai-features-grid">
          {aiFeatures.map(feature => (
            <div 
              key={feature.id} 
              className="ai-feature-card teacher"
              onClick={() => setActiveFeature(feature)}
            >
              <h3>{feature.title}</h3>
              <p>{feature.description}</p>
              <button className="feature-btn teacher">开始使用</button>
            </div>
          ))}
        </div>
      ) : (
        <div className="ai-workspace">
          <div className="workspace-header">
            <h3>{activeFeature.title}</h3>
            <button 
              className="back-btn"
              onClick={() => {
                setActiveFeature(null);
                setResult(null);
                setFormData({});
              }}
            >
              ← 返回功能选择
            </button>
          </div>

          {renderFeatureForm(activeFeature)}

          <div className="ai-actions">
            <button 
              className="submit-btn teacher"
              onClick={() => submitAIRequest(activeFeature)}
              disabled={loading || aiStatus === 'offline'}
            >
              {loading ? '🔄 AI正在分析...' : '🚀 开始分析'}
            </button>
          </div>

          {renderResult()}
        </div>
      )}
    </div>
  );
};

export default TeacherAIAssistant;