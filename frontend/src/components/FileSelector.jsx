import React, { useState, useRef } from 'react';
import './FileUpload.css';

const FileSelector = ({ 
  onFileSelect, 
  multiple = false, 
  accept = '',
  maxSize = 50, // MB
  disabled = false,
  className = ''
}) => {
  const [dragOver, setDragOver] = useState(false);
  const fileInputRef = useRef(null);

  // 支持的文件类型
  const allowedExtensions = [
    'pdf', 'doc', 'docx', 'ppt', 'pptx', 'xls', 'xlsx',
    'txt', 'md', 'jpg', 'jpeg', 'png', 'gif', 'bmp',
    'zip', 'rar', '7z', 'tar', 'gz'
  ];

  const handleFileSelect = (event) => {
    const files = Array.from(event.target.files);
    if (files.length > 0) {
      handleFiles(files);
    }
    // 清除input的值，这样可以重复选择相同文件
    event.target.value = '';
  };

  const handleDrop = (event) => {
    event.preventDefault();
    setDragOver(false);
    
    if (disabled) return;
    
    const files = Array.from(event.dataTransfer.files);
    handleFiles(files);
  };

  const handleFiles = (files) => {
    // 验证所有文件
    for (const file of files) {
      const error = validateFile(file);
      if (error) {
        alert(`文件验证失败: ${error}`);
        return;
      }
    }

    // 如果只允许单文件但选择了多个，只取第一个
    const filesToProcess = multiple ? files : files.slice(0, 1);
    
    if (onFileSelect) {
      onFileSelect(filesToProcess);
    }
  };

  const validateFile = (file) => {
    const maxFileSize = maxSize * 1024 * 1024; // 转换为字节

    if (file.size > maxFileSize) {
      return `文件大小超过限制 (最大 ${maxSize}MB)`;
    }

    const extension = getFileExtension(file.name).toLowerCase();
    if (!allowedExtensions.includes(extension)) {
      return `不支持的文件类型: ${extension}`;
    }

    return null;
  };

  const getFileExtension = (filename) => {
    if (!filename || filename.lastIndexOf('.') === -1) {
      return '';
    }
    return filename.substring(filename.lastIndexOf('.') + 1);
  };

  return (
    <div className={`file-upload-container ${className}`}>
      <div 
        className={`file-upload-area ${dragOver ? 'drag-over' : ''} ${disabled ? 'disabled' : ''}`}
        onDragOver={(e) => {
          e.preventDefault();
          if (!disabled) setDragOver(true);
        }}
        onDragLeave={(e) => {
          e.preventDefault();
          setDragOver(false);
        }}
        onDrop={handleDrop}
        onClick={() => !disabled && fileInputRef.current?.click()}
      >
        <input
          ref={fileInputRef}
          type="file"
          multiple={multiple}
          accept={accept}
          onChange={handleFileSelect}
          disabled={disabled}
          style={{ display: 'none' }}
        />
        
        <div className="upload-icon">
          📁
        </div>
        
        <div className="upload-text">
          <p className="primary-text">
            点击选择文件或拖拽到这里
          </p>
          <p className="secondary-text">
            支持 {multiple ? '多个文件' : '单个文件'}, 最大 {maxSize}MB
          </p>
        </div>
      </div>
      
      <div className="file-info">
        <div className="supported-formats">
          <span className="info-label">支持格式:</span>
          <div className="file-type-tags">
            <span className="type-tag">📕 PDF</span>
            <span className="type-tag">📘 Word</span>
            <span className="type-tag">📗 Excel</span>
            <span className="type-tag">📊 PPT</span>
            <span className="type-tag">📝 文本</span>
            <span className="type-tag">🖼️ 图片</span>
            <span className="type-tag">🗜️ 压缩包</span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default FileSelector;