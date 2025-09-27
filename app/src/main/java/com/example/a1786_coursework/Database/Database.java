package com.example.a1786_coursework.Database;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import com.example.a1786_coursework.model.Booking;
import com.example.a1786_coursework.model.Course;
import com.example.a1786_coursework.model.Customer;
import com.example.a1786_coursework.model.Teacher;
import com.example.a1786_coursework.model.Type;
import com.example.a1786_coursework.model.User;
import com.example.a1786_coursework.model.YogaClass;
import java.util.ArrayList;
import java.util.List;
public class Database extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "ManageYogaClass.db";
    public static final int DATABASE_VERSION = 1;

    public Database(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable = "CREATE TABLE IF NOT EXISTS User (" +
                "ID TEXT PRIMARY KEY, " +
                "userName TEXT, " +
                "fullName TEXT, " +
                "birthday TEXT, " +
                "email TEXT, " +
                "address TEXT, " +
                "pass TEXT, " +
                "phoneNumber TEXT)";
        db.execSQL(createUserTable);
        String createTeacherTable = "CREATE TABLE IF NOT EXISTS Teacher (" +
                "ID TEXT PRIMARY KEY, " +
                "yegetarsOfExperience REAL, " +
                "salary REAL, " +
                "typeId INTEGER, " +
                "FOREIGN KEY(ID) REFERENCES User(ID), " +
                "FOREIGN KEY(typeId) REFERENCES Type(id))";
        db.execSQL(createTeacherTable);
        String createCustomerTable = "CREATE TABLE IF NOT EXISTS Customer (" +
                "ID TEXT PRIMARY KEY, " +
                "point REAL, " +
                "memberLevel TEXT, " +
                "FOREIGN KEY(ID) REFERENCES User(ID))";
        db.execSQL(createCustomerTable);
        String createTypeTable = "CREATE TABLE IF NOT EXISTS Type (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "description TEXT)";
        db.execSQL(createTypeTable);
        String createCourseTable = "CREATE TABLE IF NOT EXISTS Course (" +
                "id INTEGER PRIMARY KEY, " +  // Loại bỏ AUTOINCREMENT
                "title TEXT, " +
                "dayOfWeek INTEGER, " +
                "startTime TEXT, " +
                "duration TEXT, " +
                "typeId INTEGER, " +
                "capacity INTEGER, " +
                "price REAL, " +
                "age INTEGER, " +
                "description TEXT, " +
                "level TEXT, " +
                "FOREIGN KEY(typeId) REFERENCES Type(id), " +
                "UNIQUE (title, dayOfWeek, startTime))";
        db.execSQL(createCourseTable);

        String createYogaClassTable = "CREATE TABLE IF NOT EXISTS YogaClass (" +
                "idClass TEXT PRIMARY KEY, " +
                "date TEXT, " +
                "total INTEGER, " +
                "available INTEGER, " +
                "teacherID TEXT, " +
                "courseID TEXT, " +
                "FOREIGN KEY(teacherID) REFERENCES Teacher(ID), " +
                "FOREIGN KEY(courseID) REFERENCES Course(id))";
        db.execSQL(createYogaClassTable);

        String createBookingTable = "CREATE TABLE IF NOT EXISTS Booking (" +
                "id TEXT PRIMARY KEY, " +
                "name TEXT, " +
                "phone TEXT, " +
                "customerID TEXT, " +
                "yogaClassID TEXT, " +
                "bookingDate TEXT, " +
                "status INTEGER, " +
                "discountedPrice REAL, " +
                "FOREIGN KEY(customerID) REFERENCES Customer(ID), " +
                "FOREIGN KEY(yogaClassID) REFERENCES YogaClass(idClass))";
        db.execSQL(createBookingTable);
    }

    @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }

    public List<YogaClass> getYogaClassesByCourseId(int courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<YogaClass> yogaClasses = new ArrayList<>();
        String query = "SELECT * FROM YogaClass WHERE courseID = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(courseId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String idClass = cursor.getString(cursor.getColumnIndexOrThrow("idClass"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                int total = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                int available = cursor.getInt(cursor.getColumnIndexOrThrow("available"));
                String teacherID = cursor.getString(cursor.getColumnIndexOrThrow("teacherID"));
                String courseID = cursor.getString(cursor.getColumnIndexOrThrow("courseID"));
                Teacher teacher = getTeacherByID(teacherID);
                Course course = getCourseByID(courseID);
                YogaClass yogaClass = new YogaClass(idClass, date, total, available, teacher, course);
                yogaClasses.add(yogaClass);
            }
            cursor.close();
        }
        return yogaClasses;
    }
    public List<Booking> getAllBooking() {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT Booking.id, Booking.bookingDate,Booking.name,Booking.phone ,Booking.status, Booking.discountedPrice, " +
                "Customer.ID AS customerID, Customer.point, Customer.memberLevel, " +
                "User.userName, User.fullName, User.birthday, User.email, User.address, User.phoneNumber, User.pass, " +
                "YogaClass.idClass AS yogaClassID, YogaClass.date, YogaClass.total, YogaClass.available, YogaClass.teacherID, YogaClass.courseID " +
                "FROM Booking " +
                "JOIN Customer ON Booking.customerID = Customer.ID " +
                "JOIN User ON Customer.ID = User.ID " +
                "JOIN YogaClass ON Booking.yogaClassID = YogaClass.idClass";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String bookingId = cursor.getString(cursor.getColumnIndexOrThrow("id"));
                String bookingDate = cursor.getString(cursor.getColumnIndexOrThrow("bookingDate"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));

                int status = cursor.getInt(cursor.getColumnIndexOrThrow("status"));
                float discountedPrice = cursor.getFloat(cursor.getColumnIndexOrThrow("discountedPrice"));

                String customerID = cursor.getString(cursor.getColumnIndexOrThrow("customerID"));
                String customerFullName = cursor.getString(cursor.getColumnIndexOrThrow("fullName"));
                String customerPhoneNumber = cursor.getString(cursor.getColumnIndexOrThrow("phoneNumber"));

                String yogaClassID = cursor.getString(cursor.getColumnIndexOrThrow("yogaClassID"));
                String yogaClassDate = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String yogaClassCourseID = cursor.getString(cursor.getColumnIndexOrThrow("courseID"));

                Booking booking = new Booking();
                booking.setId(bookingId);
                booking.setBookingDate(bookingDate);
                booking.setStatus(status == 1); // assuming status is 1 for active and 0 for inactive
                booking.setDiscountedPrice(discountedPrice);
                booking.setCustomerId(customerID);
                booking.setPhone(phone);
                booking.setName(name);
                booking.setYogaClassId(yogaClassID);

                bookingList.add(booking);

            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return bookingList;
    }

    public void addBooking(Booking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (booking.getId() == null || booking.getYogaClassId() == null) {
            Log.e("Booking", "Missing required field for booking.");
            return;
        }
        ContentValues values = new ContentValues();
        values.put("id", booking.getId());
        values.put("name", booking.getName());
        values.put("phone", booking.getPhone());
        values.put("customerID", booking.getCustomerId() != null ? booking.getCustomerId() : "");
        values.put("yogaClassID", booking.getYogaClassId());
        values.put("bookingDate", booking.getBookingDate());
        values.put("status", booking.isStatus() ? 1 : 0);
        values.put("discountedPrice", booking.getDiscountedPrice());
        db.insert("Booking", null, values);
        db.close();
    }
    public void updateBooking(Booking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("customerID", booking.getCustomerId());
        values.put("yogaClassID", booking.getYogaClassId());
        values.put("bookingDate", booking.getBookingDate());
        values.put("status", booking.isStatus());
        try {
            db.update("Booking", values, "id = ?", new String[]{booking.getId()});
        } catch (Exception e) {
            Log.e("Database", "Error updating booking: " + e.getMessage());
        }
    }

    public void deleteBooking(String bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Booking", "id = ?", new String[]{bookingId});
    }
    public void addClass(YogaClass yogaClass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("idClass", yogaClass.getIdClass());
        values.put("date", yogaClass.getDate());
        values.put("total", yogaClass.getTotal());
        values.put("available", yogaClass.getAvailable());
        values.put("teacherID", yogaClass.getTeacher().getID());
        values.put("courseID", yogaClass.getCourse().getId());

        Log.d("AddClass", "ContentValues: " + values);

        long result = db.insert("YogaClass", null, values);
        if (result == -1) {
            Log.e("AddClass", "Failed to insert row");
        } else {
            Log.d("AddClass", "Row inserted with ID: " + result);
        }

        db.insert("YogaClass", null, values);
        db.close();
    }

    public Teacher getTeacherByID(String teacherID) {
        SQLiteDatabase db = this.getReadableDatabase();
        Teacher teacher = null;
        Cursor userCursor = db.rawQuery("SELECT * FROM User WHERE ID = ?", new String[]{teacherID});
        if (userCursor.moveToFirst()) {
            String id = userCursor.getString(userCursor.getColumnIndexOrThrow("ID"));
            String userName = userCursor.getString(userCursor.getColumnIndexOrThrow("userName"));
            String email = userCursor.getString(userCursor.getColumnIndexOrThrow("email"));

            Cursor teacherCursor = db.rawQuery("SELECT * FROM Teacher WHERE ID = ?", new String[]{teacherID});
            if (teacherCursor.moveToFirst()) {
                int typeId = teacherCursor.getInt(teacherCursor.getColumnIndexOrThrow("typeId"));
                Cursor typeCursor = db.rawQuery("SELECT * FROM Type WHERE id = ?", new String[]{String.valueOf(typeId)});
                String specialization = "";
                String description = "";
                if (typeCursor.moveToFirst()) {
                    specialization = typeCursor.getString(typeCursor.getColumnIndexOrThrow("name"));
                    description = typeCursor.getString(typeCursor.getColumnIndexOrThrow("description"));
                }
                typeCursor.close();
                teacher = new Teacher();
                teacher.setID(id);
                teacher.setUserName(userName);
                teacher.setEmail(email);
                teacher.setType(new Type(specialization, description));
            }
            teacherCursor.close();
        }
        userCursor.close();
        db.close();

        return teacher;
    }
    public void updateClass(YogaClass yogaClass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("idClass", yogaClass.getIdClass());
        values.put("date", yogaClass.getDate());
        values.put("total", yogaClass.getTotal());
        values.put("available", yogaClass.getAvailable());
        values.put("teacherID", yogaClass.getTeacher().getID());
        values.put("courseID", yogaClass.getCourse().getId());

        db.update("YogaClass", values, "idClass = ?", new String[]{yogaClass.getIdClass()});
        db.close();
    }

    public void deleteClass(String idClass) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("YogaClass", "idClass = ?", new String[]{idClass});
        db.close();
    }
    public List<Course> getAllCourses() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Course> courses = new ArrayList<>();
        String query = "SELECT Course.id, Course.title, Course.dayOfWeek, Course.startTime, Course.duration, " +
                "Course.typeId, Course.capacity, Course.price, Course.age, Course.description, Course.level, " +
                "Type.id AS typeId, Type.name AS typeName, Type.description AS typeDescription " +
                "FROM Course " +
                "INNER JOIN Type ON Course.typeId = Type.id";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Integer id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                int dayOfWeek = cursor.getInt(cursor.getColumnIndexOrThrow("dayOfWeek"));
                String startTime = cursor.getString(cursor.getColumnIndexOrThrow("startTime"));
                String duration = cursor.getString(cursor.getColumnIndexOrThrow("duration"));
                int capacity = cursor.getInt(cursor.getColumnIndexOrThrow("capacity"));
                float price = cursor.getFloat(cursor.getColumnIndexOrThrow("price"));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                String level = cursor.getString(cursor.getColumnIndexOrThrow("level"));

                String typeName = cursor.getString(cursor.getColumnIndexOrThrow("typeName"));
                String typeDescription = cursor.getString(cursor.getColumnIndexOrThrow("typeDescription"));

                Type type = new Type(typeName, typeDescription);
                Course course = new Course();
                course.setIdCounter(id+1);
                course.setId(id);
                course.setTitle(title);
                course.setDayOfWeek(dayOfWeek);
                course.setStartTime(startTime);
                course.setDuration(duration);
                course.setType(type);
                course.setCapacity(capacity);
                course.setPrice(price);
                course.setAge(age);
                course.setDescription(description);
                courses.add(course);
            }
            cursor.close();
        }

        return courses;
    }

    public List<YogaClass> getAllClasses() {
        List<YogaClass> yogaClassList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("YogaClass", new String[]{"idClass", "date", "total", "available", "teacherID", "courseID"}, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                String idClass = cursor.getString(cursor.getColumnIndexOrThrow("idClass"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                int total = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                int available = cursor.getInt(cursor.getColumnIndexOrThrow("available"));
                String teacherID = cursor.getString(cursor.getColumnIndexOrThrow("teacherID"));
                String courseID = cursor.getString(cursor.getColumnIndexOrThrow("courseID"));
                Log.d("YogaClass", "Course ID from YogaClass: " + courseID);
                Teacher teacher = getTeacherByID(teacherID);
                Course course = getCourseByID(courseID);
                Log.d("YogaClass Course", "Course from YogaClass: " + course);
                YogaClass yogaClass = new YogaClass(idClass, date, total, available, teacher, course);
                yogaClass.getCourse().setId(Integer.parseInt(courseID));

                yogaClassList.add(yogaClass);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return yogaClassList;
    }

    public Course getCourseByID(String courseID) {
        SQLiteDatabase db = this.getReadableDatabase();
        Course course = null;
        Cursor cursor = null;
        try {
            // Query to get Course by courseID
            Log.d("CourseQuery", "Fetching course with ID: " + courseID);
            cursor = db.rawQuery("SELECT * FROM Course WHERE id = ?", new String[]{courseID});
            Log.d("CourseQuery", "Rows found: " + cursor.getCount());

            if (cursor.moveToFirst()) {

                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                int capacity = cursor.getInt(cursor.getColumnIndexOrThrow("capacity"));
                int dayOfWeek = cursor.getInt(cursor.getColumnIndexOrThrow("dayOfWeek"));
                String startTime = cursor.getString(cursor.getColumnIndexOrThrow("startTime"));
                String duration = cursor.getString(cursor.getColumnIndexOrThrow("duration"));
                float price = cursor.getFloat(cursor.getColumnIndexOrThrow("price"));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
                String level = cursor.getString(cursor.getColumnIndexOrThrow("level"));

                int typeId = cursor.getInt(cursor.getColumnIndexOrThrow("typeId"));
                Log.d("CourseQuery", "Type ID: " + typeId);

                Cursor typeCursor = db.rawQuery("SELECT * FROM Type WHERE id = ?", new String[]{String.valueOf(typeId)});
                Log.d("CourseQuery", "Rows found in Type table: " + typeCursor.getCount());

                String specialization = "";
                String description = "";
                if (typeCursor.moveToFirst()) {
                    specialization = typeCursor.getString(typeCursor.getColumnIndexOrThrow("name"));
                    description = typeCursor.getString(typeCursor.getColumnIndexOrThrow("description"));
                }
                typeCursor.close();

                // Create the Course object and set all fields
                Type courseType = new Type();
                courseType.setName(specialization);
                Log.d("specialization",specialization);
                courseType.setDescription(description);
                courseType.setId(typeId);
                String newtitle = courseID+ " "+ specialization +" "+level;
                course = new Course();
                course.setId(Integer.parseInt(courseID));
                course.setTitle(newtitle);
                course.setDayOfWeek(dayOfWeek);
                course.setStartTime(startTime);
                course.setDuration(duration);
                course.setType(courseType);
                course.setCapacity(capacity);
                course.setPrice(price);
                course.setAge(age);
                course.setDescription(description);


                Log.d("Course", "Course from in get in courseById: " + (course != null ? course.toString() : "null"));
                Log.d("Get Course By id", "Fetched course: " + (course != null ? course.getTitle() : "null"));
            }
        } catch (Exception e) {
            Log.e("CourseQuery", "Error fetching course: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        Log.e("Course when getCourseById", "Course: "+course);

        return course;
    }


    public boolean isCourseAvailable(String title, int dayOfWeek, String startTime) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM Course WHERE title = ? AND dayOfWeek = ? AND startTime = ?";
        Cursor cursor = db.rawQuery(query, new String[]{title, String.valueOf(dayOfWeek), startTime});

        boolean isAvailable = cursor.getCount() == 0; // Nếu không có kết quả, khóa học có thể thêm
        cursor.close();
        return isAvailable;
    }

    public void addCourse(Course course, String level) {
        if (isCourseAvailable(course.getTitle(), course.getDayOfWeek(), course.getStartTime())) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("id", course.getId());
            values.put("title", course.getTitle());
            values.put("dayOfWeek", course.getDayOfWeek());
            values.put("startTime", course.getStartTime());
            values.put("duration", course.getDuration());
            values.put("typeId", course.getType().getId());
            values.put("capacity", course.getCapacity());
            values.put("price", course.getPrice());
            values.put("age", course.getAge());
            values.put("description", course.getDescription());
            values.put("level", level);


            db.insert("Course", null, values);
        }
    }


    public void updateCourse(Course course, String level) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", course.getTitle());
            values.put("dayOfWeek", course.getDayOfWeek());
            values.put("startTime", course.getStartTime());
            values.put("duration", course.getDuration());
            values.put("typeId", course.getType().getId());
            values.put("capacity", course.getCapacity());
            values.put("price", course.getPrice());
            values.put("age", course.getAge());
            values.put("description", course.getDescription());
            values.put("level", level);
            String selectQuery = "SELECT * FROM Course WHERE id = ?";
            cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(course.getId())});
            if (cursor != null && cursor.moveToFirst()) {
                Log.d("Database", "Course with ID " + course.getId() + " found, proceeding with update.");

                String oldTitle = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String oldStartTime = cursor.getString(cursor.getColumnIndexOrThrow("startTime"));

                Log.d("Database", "Old Title: " + oldTitle + ", New Title: " + course.getTitle());
                Log.d("Database", "Old Start Time: " + oldStartTime + ", New Start Time: " + course.getStartTime());

                cursor.close();
                int result = db.update("Course", values, "id = ?", new String[]{String.valueOf(course.getId())});
                if (result > 0) {
                    Log.d("Database", "Course updated successfully");
                } else {
                    Log.e("Database", "Error updating course: No rows affected");
                }
            } else {
                Log.e("Database", "Course with ID " + course.getId() + " not found");
            }
        } catch (SQLException e) {
            Log.e("Database", "SQLException: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();  // Ensure that the database is closed after the operation
        }
    }

    public void deleteCourse(String courseID) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Course", "id = ?", new String[]{courseID});
        db.close();
    }

    public List<Customer> getAllCustomers() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Customer> customers = new ArrayList<>();
        String query = "SELECT Customer.ID, Customer.point, Customer.memberLevel, \n" +
                "       User.userName,User.pass, User.fullName, User.birthday, User.email, User.address, User.phoneNumber\n " +
                "FROM Customer " +
                "INNER JOIN User ON Customer.ID = User.ID";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String customerId = cursor.getString(cursor.getColumnIndexOrThrow("ID"));
                float point = cursor.getFloat(cursor.getColumnIndexOrThrow("point"));
                String memberLevel = cursor.getString(cursor.getColumnIndexOrThrow("memberLevel"));

                String userName = cursor.getString(cursor.getColumnIndexOrThrow("userName"));
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow("fullName"));
                String birthday = cursor.getString(cursor.getColumnIndexOrThrow("birthday"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                String phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow("phoneNumber"));
                String pass = cursor.getString(cursor.getColumnIndexOrThrow("pass"));

                Customer customer = new Customer(customerId, userName, fullName, birthday, email, address, pass, phoneNumber, point);
                customers.add(customer);
            }
            cursor.close();
        }
        return customers;
    }
    public List<Teacher> getAllTeachers() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Teacher> teachers = new ArrayList<>();
        String query = "SELECT Teacher.ID, Teacher.yearsOfExperience, Teacher.salary, Teacher.typeId, " +
                "User.userName, User.fullName, User.birthday, User.email, User.address, User.pass,User.phoneNumber, " +
                "Type.id AS typeId, Type.name AS typeName, Type.description AS typeDescription " +
                "FROM Teacher " +
                "INNER JOIN User ON Teacher.ID = User.ID " +
                "INNER JOIN Type ON Teacher.typeId = Type.id";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String teacherId = cursor.getString(cursor.getColumnIndexOrThrow("ID"));
                float yearsOfExperience = cursor.getFloat(cursor.getColumnIndexOrThrow("yearsOfExperience"));
                float salary = cursor.getFloat(cursor.getColumnIndexOrThrow("salary"));
                String userName = cursor.getString(cursor.getColumnIndexOrThrow("userName"));
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow("fullName"));
                String birthday = cursor.getString(cursor.getColumnIndexOrThrow("birthday"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                String phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow("phoneNumber"));
                String pass = cursor.getString(cursor.getColumnIndexOrThrow("pass"));
                String typeName = cursor.getString(cursor.getColumnIndexOrThrow("typeName"));
                String typeDescription = cursor.getString(cursor.getColumnIndexOrThrow("typeDescription"));
                Type type = new Type(typeName, typeDescription);
                Teacher teacher = new Teacher(teacherId, userName, fullName, birthday, email, address,
                        pass, phoneNumber, yearsOfExperience, salary, type);
                teachers.add(teacher);
            }
            cursor.close();
        }
        return teachers;
    }

    public boolean isUserExists(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM User WHERE ID = ?";
        Cursor cursor = db.rawQuery(query, new String[]{id});

        if (cursor != null) {
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();
            return count > 0;
        }
        return false;
    }

    public boolean checkCourseIdExists(String courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT 1 FROM Course WHERE id = ?";
        Cursor cursor = db.rawQuery(query, new String[] { courseId });
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }
    public boolean checkCourseUniqueFieldsExist(String title, String dayOfWeek, String startTime, String courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM Course WHERE title = ? AND dayOfWeek = ? AND startTime = ? AND id != ?";
        Cursor cursor = db.rawQuery(query, new String[]{ title, dayOfWeek, startTime,courseId });
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }
    public void addTeacher(Teacher teacher) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues userValues = new ContentValues();
        userValues.put("ID", teacher.getID());
        userValues.put("userName", teacher.getUserName());
        userValues.put("fullName", teacher.getFullName());
        userValues.put("birthday", teacher.getBirthday());
        userValues.put("email", teacher.getEmail());
        userValues.put("address", teacher.getAddress());
        userValues.put("pass", teacher.getPass());
        userValues.put("phoneNumber", teacher.getPhoneNumber());
        db.insert("User", null, userValues);

        ContentValues teacherValues = new ContentValues();
        teacherValues.put("ID", teacher.getID());
        teacherValues.put("yearsOfExperience", teacher.getYearsOfExperience());
        teacherValues.put("salary", teacher.getSalary());
        teacherValues.put("typeId", teacher.getType().getId());

        db.insert("Teacher", null, teacherValues);
        db.close();
    }

    public void addCustomer(Customer customer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues userValues = new ContentValues();

        userValues.put("ID", customer.getID());
        userValues.put("userName", customer.getUserName());
        userValues.put("fullName", customer.getFullName());
        userValues.put("birthday", customer.getBirthday());
        userValues.put("email", customer.getEmail());
        userValues.put("address", customer.getAddress());
        userValues.put("pass", customer.getPass());
        userValues.put("phoneNumber", customer.getPhoneNumber());
        long userResult = db.insert("User", null, userValues);

        ContentValues customerValues = new ContentValues();
        customerValues.put("ID", customer.getID());
        customerValues.put("point", customer.getPoint());
        customerValues.put("memberLevel", customer.getMember().toString());
        long customerResult = db.insert("Customer", null, customerValues);

        if (userResult == -1 || customerResult == -1) {
            Log.d("CustomerFragmentError","Lỗi khi thêm customer" );
        } else {
            Log.d("CustomerFragmentError","Customer đã được thêm thành công" );
        }

        db.close();
    }

    public void updateTeacher(Teacher teacher) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues userValues = new ContentValues();
        userValues.put("userName", teacher.getUserName());
        userValues.put("fullName", teacher.getFullName());
        userValues.put("birthday", teacher.getBirthday());
        userValues.put("email", teacher.getEmail());
        userValues.put("address", teacher.getAddress());
        userValues.put("pass", teacher.getPass());
        userValues.put("phoneNumber", teacher.getPhoneNumber());
        int userRowsAffected = db.update("User", userValues, "ID = ?", new String[]{teacher.getID()});
        Log.d("TeacherFragment", "User update rows affected: " + userRowsAffected);
        ContentValues teacherValues = new ContentValues();
        teacherValues.put("yearsOfExperience", teacher.getYearsOfExperience());
        teacherValues.put("salary", teacher.getSalary());
        teacherValues.put("typeId", teacher.getType().getId());
        int teacherRowsAffected = db.update("Teacher", teacherValues, "ID = ?", new String[]{teacher.getID()});
        Log.d("TeacherFragment", "Teacher update rows affected: " + teacherRowsAffected);

        db.close();
    }

    public void updateCustomer(Customer customer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues userValues = new ContentValues();
        userValues.put("userName", customer.getUserName());
        userValues.put("fullName", customer.getFullName());
        userValues.put("birthday", customer.getBirthday());
        userValues.put("email", customer.getEmail());
        userValues.put("address", customer.getAddress());
        userValues.put("pass", customer.getPass());
        userValues.put("phoneNumber", customer.getPhoneNumber());
        db.update("User", userValues, "ID = ?", new String[]{customer.getID()});
        ContentValues customerValues = new ContentValues();
        customerValues.put("point", customer.getPoint());
        customerValues.put("memberLevel", customer.getMember().toString());

        db.update("Customer", customerValues, "ID = ?", new String[]{customer.getID()});
        db.close();
    }
    public List<Type> getAllTypes() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Type> types = new ArrayList<>();
        Cursor cursor = db.query("Type", new String[]{"id", "name", "description"}, null, null, null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                Type type = new Type(name, description);
                type.setIdCounter(id+1);
                type.setId(id);
                types.add(type);
            }
            cursor.close();
        }
        return types;
    }

    public long addType(Type type) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", type.getName());
        values.put("description", type.getDescription());
        return db.insert("Type", null, values);
    }
    public int updateType(Type type) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", type.getName());
        values.put("description", type.getDescription());
        return db.update("Type", values, "id = ?", new String[]{String.valueOf(type.getId())});
    }
    public int deleteType(int typeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("Type", "id = ?", new String[]{String.valueOf(typeId)});
    }
    public void deleteTeacher(String teacherID) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Teacher", "ID = ?", new String[]{teacherID});
        db.delete("User", "ID = ?", new String[]{teacherID});
        db.close();
    }
    public void deleteCustomer(String customerID) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Customer", "ID = ?", new String[]{customerID});
        db.delete("User", "ID = ?", new String[]{customerID});
        db.close();
    }
    public void deleteClassesByCourseId(int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("YogaClass", "courseID = ?", new String[]{String.valueOf(courseId)});
        db.close();
    }

}
