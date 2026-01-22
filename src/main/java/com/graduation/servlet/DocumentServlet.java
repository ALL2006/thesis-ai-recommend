package com.graduation.servlet;

import com.graduation.dao.DocumentDAO;
import com.graduation.dao.SelectionDAO;
import com.graduation.model.Document;
import com.graduation.model.Selection;
import com.graduation.util.FileUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.List;

/**
 * 文档管理Servlet
 */
public class DocumentServlet extends HttpServlet {

    private DocumentDAO documentDAO = new DocumentDAO();
    private SelectionDAO selectionDAO = new SelectionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/list":
                handleList(request, response);
                break;
            case "/download":
                handleDownload(request, response);
                break;
            case "/delete":
                handleDelete(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/upload":
                handleUpload(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String selectionIdStr = request.getParameter("selectionId");
        if (selectionIdStr == null || selectionIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            List<Document> documents = documentDAO.findBySelectionId(Integer.parseInt(selectionIdStr));
            request.setAttribute("documents", documents);
            request.setAttribute("selectionId", selectionIdStr);

            Selection selection = selectionDAO.findById(Integer.parseInt(selectionIdStr));
            request.setAttribute("selection", selection);

            request.getRequestDispatcher("/pages/common/document-list.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleUpload(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 检查是否为multipart上传
        String contentType = request.getContentType();
        if (contentType == null || !contentType.startsWith("multipart/form-data")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "必须是multipart/form-data请求");
            return;
        }

        try {
            // 获取上传目录
            String uploadDir = FileUtil.getUploadDirPath(getServletContext().getRealPath("/"));
            FileUtil.ensureDirExists(uploadDir);

            // 使用Apache Commons FileUpload处理文件上传
            org.apache.commons.fileupload.FileItemFactory factory = new org.apache.commons.fileupload.disk.DiskFileItemFactory();
            org.apache.commons.fileupload.servlet.ServletFileUpload upload = new org.apache.commons.fileupload.servlet.ServletFileUpload(factory);
            upload.setSizeMax(FileUtil.getMaxFileSize());

            List<org.apache.commons.fileupload.FileItem> items = upload.parseRequest(request);

            Integer selectionId = null;
            String docType = null;
            org.apache.commons.fileupload.FileItem fileItem = null;

            for (org.apache.commons.fileupload.FileItem item : items) {
                if (item.isFormField()) {
                    String fieldName = item.getFieldName();
                    String value = item.getString("UTF-8");

                    if ("selectionId".equals(fieldName)) {
                        selectionId = Integer.parseInt(value);
                    } else if ("docType".equals(fieldName)) {
                        docType = value;
                    }
                } else {
                    fileItem = item;
                }
            }

            // 验证参数
            if (selectionId == null || docType == null || fileItem == null || fileItem.getSize() == 0) {
                request.setAttribute("error", "参数不完整");
                request.getRequestDispatcher("/pages/common/document-upload.jsp").forward(request, response);
                return;
            }

            // 验证文件类型
            String fileName = fileItem.getName();
            if (!FileUtil.isAllowedFileType(fileName)) {
                request.setAttribute("error", "不支持的文件类型，仅支持：pdf, doc, docx, xls, xlsx, ppt, pptx, zip, rar");
                request.getRequestDispatcher("/pages/common/document-upload.jsp").forward(request, response);
                return;
            }

            // 验证文件大小
            if (!FileUtil.isAllowedFileSize(fileItem.getSize())) {
                request.setAttribute("error", "文件大小不能超过" + FileUtil.formatFileSize(FileUtil.getMaxFileSize()));
                request.getRequestDispatcher("/pages/common/document-upload.jsp").forward(request, response);
                return;
            }

            // 生成唯一文件名并保存
            String uniqueFileName = FileUtil.generateUniqueFileName(fileName);
            String filePath = uploadDir + File.separator + uniqueFileName;
            File file = new File(filePath);
            fileItem.write(file);

            // 保存到数据库
            Document document = new Document();
            document.setSelectionId(selectionId);
            document.setDocType(docType);
            document.setFileName(fileName);
            document.setFilePath(filePath);
            document.setStatus("submitted");

            documentDAO.insert(document);

            response.sendRedirect(request.getContextPath() + "/document/list?selectionId=" + selectionId + "&success=上传成功");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "上传失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/common/document-upload.jsp").forward(request, response);
        }
    }

    private void handleDownload(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String documentIdStr = request.getParameter("id");
        if (documentIdStr == null || documentIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Document document = documentDAO.findById(Integer.parseInt(documentIdStr));
            if (document == null) {
                request.setAttribute("error", "文档不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            File file = new File(document.getFilePath());
            if (!file.exists()) {
                request.setAttribute("error", "文件不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            // 设置响应头
            response.setContentType("application/octet-stream");
            String encodedFileName = URLEncoder.encode(document.getFileName(), "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");
            response.setContentLength((int) file.length());

            // 输出文件
            try (InputStream in = new FileInputStream(file);
                 OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "下载失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String documentIdStr = request.getParameter("id");
        if (documentIdStr == null || documentIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Document document = documentDAO.findById(Integer.parseInt(documentIdStr));
            if (document == null) {
                request.setAttribute("error", "文档不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            // 删除物理文件
            FileUtil.deleteFile(document.getFilePath());

            // 删除数据库记录
            documentDAO.delete(Integer.parseInt(documentIdStr));

            response.sendRedirect(request.getContextPath() + "/document/list?selectionId=" + document.getSelectionId() + "&success=删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/document/list?error=" + e.getMessage());
        }
    }
}
