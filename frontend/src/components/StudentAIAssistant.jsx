import React, { useState, useEffect } from 'react';
import '../ai-assistant.css';

const StudentAIAssistant = ({ user }) => {
  const [activeFeature, setActiveFeature] = useState(null);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [formData, setFormData] = useState({});
  const [aiStatus, setAiStatus] = useState('checking');

  const API_BASE_URL = 'http://localhost:8080/api/ai';

  // AI功能列表
  const aiFeatures = [
    {
      id: 'qa',
      title: '🎯 智能问答助手',
      description: '针对课程内容的专业答疑，支持各学科问题解答',
      endpoint: '/student/qa'
    },
    {
      id: 'assignment',
      title: '📝 作业辅导',
      description: '提供解题思路和学习指导，培养独立思考能力',
      endpoint: '/student/assignment-help'
    },
    {
      id: 'studyplan',
      title: '📅 学习计划生成',
      description: '根据个人情况定制专属学习计划和目标',
      endpoint: '/student/study-plan'
    },
    {
      id: 'summary',
      title: '📚 知识点总结',
      description: '自动提炼课程重点，帮助高效复习',
      endpoint: '/student/knowledge-summary'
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

      switch (feature.id) {
        case 'qa':
          requestBody = new URLSearchParams({
            question: formData.question || '',
            courseContent: formData.courseContent || '',
            studentLevel: formData.studentLevel || '初学者'
          }).toString();
          break;
        
        case 'assignment':
          requestBody = new URLSearchParams({
            assignment: formData.assignment || '',
            studentQuestion: formData.studentQuestion || ''
          }).toString();
          break;
        
        case 'studyplan':
          const courseProgress = {
            currentChapter: formData.currentChapter || 1,
            completedActivities: formData.completedActivities || 0,
            timeSpent: formData.timeSpent || 0
          };
          
          // 添加JWT token到headers
          const token = localStorage.getItem('token');
          const requestHeaders = {
            'Content-Type': 'application/json',
          };
          if (token) {
            requestHeaders['Authorization'] = `Bearer ${token}`;
          }

          const response = await fetch(endpoint, {
            method: 'POST',
            headers: requestHeaders,
            body: JSON.stringify(courseProgress)
          });
          
          const data = await response.json();
          setResult(data);
          setLoading(false);
          return;
        
        case 'summary':
          requestBody = new URLSearchParams({
            courseContent: formData.courseContent || '',
            chapterTitle: formData.chapterTitle || ''
          }).toString();
          break;
      }

      // 添加JWT token到headers
      const token = localStorage.getItem('token');
      const requestHeaders = {
        'Content-Type': 'application/x-www-form-urlencoded',
      };
      if (token) {
        requestHeaders['Authorization'] = `Bearer ${token}`;
      }

      const response = await fetch(endpoint, {
        method: 'POST',
        headers: requestHeaders,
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
      case 'qa':
        return (
          <div className="ai-form">
            <div className="form-group">
              <label>您的问题：</label>
              <textarea
                placeholder="请输入您想要咨询的问题..."
                value={formData.question || ''}
                onChange={(e) => handleInputChange('question', e.target.value)}
                rows="3"
              />
            </div>
            <div className="form-group">
              <label>相关课程内容：</label>
              <textarea
                placeholder="请描述相关的课程内容或背景信息..."
                value={formData.courseContent || ''}
                onChange={(e) => handleInputChange('courseContent', e.target.value)}
                rows="2"
              />
            </div>
            <div className="form-group">
              <label>您的学习水平：</label>
              <select
                value={formData.studentLevel || '初学者'}
                onChange={(e) => handleInputChange('studentLevel', e.target.value)}
              >
                <option value="初学者">初学者</option>
                <option value="中级">中级</option>
                <option value="高级">高级</option>
              </select>
            </div>
          </div>
        );

      case 'assignment':
        return (
          <div className="ai-form">
            <div className="form-group">
              <label>作业内容：</label>
              <textarea
                placeholder="请粘贴或输入作业题目..."
                value={formData.assignment || ''}
                onChange={(e) => handleInputChange('assignment', e.target.value)}
                rows="4"
              />
            </div>
            <div className="form-group">
              <label>您的疑问：</label>
              <textarea
                placeholder="请描述您在作业中遇到的具体问题..."
                value={formData.studentQuestion || ''}
                onChange={(e) => handleInputChange('studentQuestion', e.target.value)}
                rows="2"
              />
            </div>
          </div>
        );

      case 'studyplan':
        return (
          <div className="ai-form">
            <div className="form-row">
              <div className="form-group">
                <label>当前章节：</label>
                <input
                  type="number"
                  placeholder="章节号"
                  value={formData.currentChapter || ''}
                  onChange={(e) => handleInputChange('currentChapter', e.target.value)}
                />
              </div>
              <div className="form-group">
                <label>已完成活动数：</label>
                <input
                  type="number"
                  placeholder="完成的活动数量"
                  value={formData.completedActivities || ''}
                  onChange={(e) => handleInputChange('completedActivities', e.target.value)}
                />
              </div>
            </div>
            <div className="form-group">
              <label>累计学习时间（小时）：</label>
              <input
                type="number"
                placeholder="总学习时间"
                value={formData.timeSpent || ''}
                onChange={(e) => handleInputChange('timeSpent', e.target.value)}
              />
            </div>
          </div>
        );

      case 'summary':
        return (
          <div className="ai-form">
            <div className="form-group">
              <label>章节标题：</label>
              <input
                type="text"
                placeholder="例如：数据结构与算法 - 第三章"
                value={formData.chapterTitle || ''}
                onChange={(e) => handleInputChange('chapterTitle', e.target.value)}
              />
            </div>
            <div className="form-group">
              <label>课程内容：</label>
              <textarea
                placeholder="请粘贴需要总结的课程内容..."
                value={formData.courseContent || ''}
                onChange={(e) => handleInputChange('courseContent', e.target.value)}
                rows="6"
              />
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
          {result.answer && (
            <div className="result-section">
              <h5>💡 回答：</h5>
              <p>{result.answer}</p>
            </div>
          )}
          {result.guidance && (
            <div className="result-section">
              <h5>📚 指导：</h5>
              <p>{result.guidance}</p>
            </div>
          )}
          {result.studyPlan && (
            <div className="result-section">
              <h5>📅 学习计划：</h5>
              <p>{result.studyPlan}</p>
            </div>
          )}
          {result.summary && (
            <div className="result-section">
              <h5>📝 总结：</h5>
              <p>{result.summary}</p>
            </div>
          )}
          {result.keyPoints && result.keyPoints.length > 0 && (
            <div className="result-section">
              <h5>🎯 关键点：</h5>
              <ul>
                {result.keyPoints.map((point, index) => (
                  <li key={index}>{point}</li>
                ))}
              </ul>
            </div>
          )}
          {result.recommendations && result.recommendations.length > 0 && (
            <div className="result-section">
              <h5>💡 建议：</h5>
              <ul>
                {result.recommendations.map((rec, index) => (
                  <li key={index}>{rec}</li>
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
        <h2>🤖 AI学习助手</h2>
        <p>智能化学习支持，提升学习效率和质量</p>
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
              className="ai-feature-card"
              onClick={() => setActiveFeature(feature)}
            >
              <h3>{feature.title}</h3>
              <p>{feature.description}</p>
              <button className="feature-btn">开始使用</button>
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
              className="submit-btn"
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

export default StudentAIAssistant;