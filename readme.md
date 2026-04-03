cd backend

# Build project
mvn clean package -DskipTests

# Chạy thử (không docker)
mvn spring-boot:run


# Dừng tất cả container
docker compose down

# Xóa cache build để Docker build lại sạch
docker builder prune -f

# Build và chạy lại
docker compose up --build