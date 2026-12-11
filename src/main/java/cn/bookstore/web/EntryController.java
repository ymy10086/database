package cn.bookstore.web;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class EntryController {
    private final JdbcTemplate jdbc;
    private final DataSourceProperties database;

    public EntryController(JdbcTemplate jdbc, DataSourceProperties database) {
        this.jdbc = jdbc;
        this.database = database;
    }

    @GetMapping("/")
    public String storefront() {
        return "storefront";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }

    @PostMapping("/admin/database-check")
    public String checkDatabase(Model model) {
        String message;
        if (!StringUtils.hasText(database.getUsername())) {
            message = "尚未配置数据库账号。请按 README 设置环境变量，再重新启动应用。";
        } else {
            try {
                Integer result = jdbc.queryForObject("SELECT 1", Integer.class);
                message = Integer.valueOf(1).equals(result)
                        ? "连接成功，MySQL 已返回 1。"
                        : "连接已建立，但查询结果异常。";
            } catch (DataAccessException exception) {
                message = "连接失败。请检查 MySQL 服务、库名、账号及其权限，再重试。";
            }
        }
        model.addAttribute("databaseMessage", message);
        return "admin";
    }
}
