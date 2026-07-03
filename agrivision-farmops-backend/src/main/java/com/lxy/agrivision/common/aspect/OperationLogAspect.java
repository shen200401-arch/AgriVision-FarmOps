package com.lxy.agrivision.common.aspect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lxy.agrivision.auth.security.LoginUser;
import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.utils.RequestUtils;
import com.lxy.agrivision.system.entity.SysOperationLog;
import com.lxy.agrivision.system.service.SysLogService;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private static final Set<String> SENSITIVE_WORDS = Set.of(
            "password", "token", "authorization", "secret", "credential");

    private final SysLogService logService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(record)")
    public Object record(ProceedingJoinPoint joinPoint, OperationLogRecord record) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable throwable) {
            error = throwable;
            throw throwable;
        } finally {
            saveLog(joinPoint, record, result, error, System.currentTimeMillis() - start);
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OperationLogRecord record,
                         Object result, Throwable error, long costMs) {
        try {
            HttpServletRequest request = currentRequest();
            LoginUser loginUser = currentLoginUser();

            SysOperationLog operationLog = new SysOperationLog();
            operationLog.setModule(record.module());
            operationLog.setOperation(record.operation());
            operationLog.setMethodName(joinPoint.getSignature().toLongString());
            operationLog.setRequestMethod(request == null ? null : request.getMethod());
            operationLog.setRequestUri(request == null ? null : request.getRequestURI());
            operationLog.setOperatorId(loginUser == null ? null : loginUser.getUserId());
            operationLog.setOperatorName(loginUser == null ? null : loginUser.getUsername());
            operationLog.setOperationIp(request == null ? null : RequestUtils.getClientIp(request));
            operationLog.setRequestParams(serializeArguments(joinPoint.getArgs()));
            operationLog.setResultSummary(error == null ? truncate(serialize(result), 500) : null);
            operationLog.setStatus(error == null ? 1 : 0);
            operationLog.setErrorMessage(error == null ? null : truncate(error.getMessage(), 1000));
            operationLog.setOperationTime(LocalDateTime.now());
            operationLog.setCostMs(costMs);
            logService.saveOperationLog(operationLog);
        } catch (Exception exception) {
            log.error("Failed to save operation log", exception);
        }
    }

    private String serializeArguments(Object[] arguments) {
        ArrayNode arrayNode = objectMapper.createArrayNode();
        for (Object argument : arguments) {
            if (argument == null
                    || argument instanceof ServletRequest
                    || argument instanceof ServletResponse
                    || argument instanceof BindingResult) {
                continue;
            }
            if (argument instanceof MultipartFile multipartFile) {
                arrayNode.add(fileMetadata(multipartFile));
                continue;
            }
            if (argument instanceof Collection<?> collection
                    && collection.stream().allMatch(item -> item instanceof MultipartFile)) {
                ArrayNode files = objectMapper.createArrayNode();
                collection.forEach(item -> files.add(fileMetadata((MultipartFile) item)));
                arrayNode.add(files);
                continue;
            }
            if (argument instanceof CharSequence text && isSensitiveText(text.toString())) {
                arrayNode.add("******");
                continue;
            }
            JsonNode node = objectMapper.valueToTree(argument);
            maskSensitiveFields(node);
            arrayNode.add(node);
        }
        return truncate(arrayNode.toString(), 4000);
    }

    private ObjectNode fileMetadata(MultipartFile file) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("originalName", file.getOriginalFilename());
        node.put("contentType", file.getContentType());
        node.put("size", file.getSize());
        return node;
    }

    private boolean isSensitiveText(String value) {
        String trimmed = value.trim();
        return trimmed.regionMatches(true, 0, "Bearer ", 0, 7)
                || trimmed.matches("^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$");
    }

    private void maskSensitiveFields(JsonNode node) {
        if (node instanceof ObjectNode objectNode) {
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                String lowerName = field.getKey().toLowerCase(Locale.ROOT);
                if (SENSITIVE_WORDS.stream().anyMatch(lowerName::contains)) {
                    objectNode.put(field.getKey(), "******");
                } else {
                    maskSensitiveFields(field.getValue());
                }
            }
        } else if (node.isArray()) {
            node.forEach(this::maskSensitiveFields);
        }
    }

    private String serialize(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            return value.getClass().getSimpleName();
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private LoginUser currentLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser
                ? loginUser : null;
    }

    private String truncate(String value, int maxLength) {
        return value == null || value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
