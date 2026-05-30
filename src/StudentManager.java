
import java.sql.*;
import java.util.Scanner;

public class StudentManager {
    public static final String url = "jdbc:mysql://localhost:3306/studentsystem";
    public static final String user = "root";
    public static final String password = "Wojiaozuo250.";
    private static Scanner sc = new Scanner(System.in);


    public static void main(String[] args) {
        while (true) {
            System.out.println("================学生信息管理系统================");
            System.out.println("1. 添加学生");
            System.out.println("2. 查询所有学生");
            System.out.println("3. 根据学号查询学生");
            System.out.println("4. 更新学生信息");
            System.out.println("5. 删除学生");
            System.out.println("6. 退出");
            System.out.print("请选择: ");
            String choose = sc.nextLine().trim();
            switch (choose) {
                case "1":
                    addStudent();
                    break;
                case "2":
                    listAllStudents();
                    break;
                case "3":
                    queryStudentById();
                    break;
                case "4":
                    updateStudent();
                    break;
                case "5":
                   deleteStudent();
                    break;
                case "6":
                    System.out.println("退出系统");
                    return;
                default:
                    System.out.println("无效输入，请重新选择");
            }
        }
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    //    1.添加学生
    private static void addStudent() {
        System.out.print("请输入学号:");
        String id = sc.nextLine().trim();
        System.out.print("请输入姓名:");
        String name = sc.nextLine().trim();
        System.out.print("请输入年龄:");
        int age = 0;
        try {
            age = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("年龄必须是整数!");
            return;
        }

//        1.检查学号是否存在
        String checkSql = "select 1 from student where id = ?";
        try (Connection connection = getConnection();
             PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
            checkStmt.setString(1, id);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("学号 " + id + " 已存在,添加失败!");
                    return;
                }
            }
        } catch (SQLException e) {
            System.out.println("检查学号时出错:" + e.getMessage());
        }

        try (Connection conn = getConnection();) {
            PreparedStatement ps = conn.prepareStatement("insert into student (id, name, age)values(?,?,?)");
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setInt(3, age);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("添加学生成功!");
            }
        } catch (SQLException e) {
            System.out.println("添加学生失败:" + e.getMessage());
            return;
        }
    }

    //    2.列出所有学生
    private static void listAllStudents() {
        String listAllSql = "select * from student";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(listAllSql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("=============学生列表=============");
            boolean flag = true;
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                System.out.printf("学号: %s, 姓名: %s, 年龄: %d%n", id, name, age);
                flag = false;
            }
            if (flag) {
                System.out.println("暂无学生信息!");
            }
        } catch (SQLException e) {
            System.out.println("查询失败:" + e.getMessage());
        }
    }

    //    3.根据学号查找学生
    private static void queryStudentById() {
        System.out.print("请输入要查询的学生学号:");
        String uid = sc.nextLine().trim();
        String querySql = "select * from student where id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(querySql)) {
            ps.setString(1, uid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("id");
                    String name = rs.getString("name");
                    int age = rs.getInt("age");
                    System.out.printf("学号: %s, 姓名: %s, 年龄: %d%n", id, name, age);
                } else {
                    System.out.println("未找到学号为 " + uid + " 的学生信息!");
                }
            }
        } catch (SQLException e) {
            System.out.println("查询失败:" + e.getMessage());
        }
    }

    //    4.更新学生信息
    private static void updateStudent() {
        System.out.print("请输入要修改的学生的学号:");
        String id = sc.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("学号不能为空!");
            return;
        }
        if (!studentExists(id)) {
            System.out.println("学号: " + id + " 不存在,修改失败!");
            return;
        }
        System.out.println("请选择要修改的字段:");
        System.out.println("1. 修改姓名");
        System.out.println("2. 修改年龄");
        System.out.println("3. 同时修改姓名和年龄");
        System.out.print("请输入选项: ");
        String option = sc.nextLine().trim();

        String updateSql = null;
        switch (option) {
            case "1":
                System.out.print("请输入新的名字:");
                String newname = sc.nextLine().trim();
                if (newname.isEmpty()) {
                    System.out.println("新名字不能为空!");
                    return;
                }
                updateSql = "update student set name = ? where id = ?";
                try (Connection connection = getConnection();
                     PreparedStatement ps = connection.prepareStatement(updateSql)) {
                    ps.setString(1, newname);
                    ps.setString(2, id);
                    int rows = ps.executeUpdate();
                    System.out.println(rows > 0 ? "更新成功" : "更新失败");
                } catch (SQLException e) {
                    System.out.println("更新失败:" + e.getMessage());
                }
                break;
            case "2":
                System.out.print("请输入新的年龄: ");
                int newAge;
                try {
                    newAge = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("年龄必须是整数");
                    return;
                }
                updateSql = "UPDATE student SET age = ? WHERE id = ?";
                try (Connection conn = getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setInt(1, newAge);
                    pstmt.setString(2, id);
                    int rows = pstmt.executeUpdate();
                    System.out.println(rows > 0 ? "更新成功" : "更新失败");
                } catch (SQLException e) {
                    System.out.println("更新失败: " + e.getMessage());
                }
                break;
            case "3":
                System.out.print("请输入新的姓名: ");
                String bothName = sc.nextLine().trim();
                if (bothName.isEmpty()) {
                    System.out.println("姓名不能为空");
                    return;
                }
                System.out.print("请输入新的年龄: ");
                int bothAge;
                try {
                    bothAge = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("年龄必须是整数");
                    return;
                }
                updateSql = "UPDATE student SET name = ?, age = ? WHERE id = ?";
                try (Connection conn = getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setString(1, bothName);
                    pstmt.setInt(2, bothAge);
                    pstmt.setString(3, id);
                    int rows = pstmt.executeUpdate();
                    System.out.println(rows > 0 ? "更新成功" : "更新失败");
                } catch (SQLException e) {
                    System.out.println("更新失败: " + e.getMessage());
                }
                break;
            default:
                System.out.println("无效选项");

        }
    }

    //    5.删除学生
    private static void deleteStudent() {
        System.out.print("请输入要删除的学生学号: ");
        String id = sc.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("学号不能为空");
            return;
        }
        if (!studentExists(id)) {
            System.out.println("学号 " + id + " 不存在，无法删除");
            return;
        }
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("删除成功");
            } else {
                System.out.println("删除失败，请重试");
            }
        } catch (SQLException e) {
            System.out.println("删除失败: " + e.getMessage());
        }
    }

    //    辅助方法,检查学号是否存在
    private static boolean studentExists(String id) {
        String sql = "SELECT 1 FROM student WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("检查学号时出错: " + e.getMessage());
            return false;
        }
    }


}
