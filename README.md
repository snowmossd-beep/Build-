# EcoSword Plugin (Paper / Folia / Canvas 1.21.11)

## Tính năng chính
- **Phiên bản hỗ trợ:** Minecraft **1.21.11** (`api-version: "1.21.11"`), tương thích đa luồng **Folia & Canvas** (`folia-supported: true`).
- **18 kỹ năng huyền thoại**, mỗi kỹ năng gắn với **1 vật phẩm riêng biệt** trong Minecraft:
  1. **Lôi Phạt Thiên** (`LIGHTNING_ROD`)
  2. **Hỏa Bạo Vòng** (`BLAZE_POWDER`)
  3. **Hàn Băng Phá** (`BLUE_ICE`)
  4. **Ảnh Độn Truy Kích** (`ENDER_PEARL`)
  5. **Cuồng Phong Trảm** (`WIND_CHARGE`)
  6. **Địa Chấn Liệt** (`HEAVY_CORE`)
  7. **Độc Nha Hủ Thực** (`SPIDER_EYE`)
  8. **Nhật Diệu Liệt Quang** (`GLOWSTONE_DUST`)
  9. **Hư Không Liệt Phách** (`ECHO_SHARD`)
  10. **Huyết Thực Hồi Sinh** (`REDSTONE`)
  11. **Tinh Thạch Giáng Thế** (`AMETHYST_SHARD`)
  12. **Thánh Thuẫn Hộ Thể** (`TOTEM_OF_UNDYING`)
  13. **Trọng Lực Hút Hồn** (`LODESTONE`)
  14. **Âm Ba Chấn Phá** (`GOAT_HORN`)
  15. **Dung Nham Trào Dâng** (`MAGMA_CREAM`)
  16. **Bão Tố Cuộn Trào** (`TRIDENT`)
  17. **Đoạt Hồn Trảm** (`SOUL_LANTERN`)
  18. **Thiên Phán Chí Tôn** (`NETHER_STAR`)

## Thao tác & Lệnh
- `/ecosword give` — Nhận thanh kiếm **Eco Sword — Huyền Thoại**.
- `/ecosword gui` hoặc **Shift + Chuột phải** — Mở giao diện chọn trực quan cả 18 kỹ năng.
- **Chuột phải** — Tung kỹ năng đang chọn (tự động đồng bộ nếu cầm item kích hoạt ở tay phụ).
- **Shift + Chuột trái** — Đổi nhanh sang kỹ năng tiếp theo.
- `/ecosword skill <1-18>` & `/ecosword list` — Chọn nhanh bằng lệnh hoặc xem danh sách.

## Cách biên dịch ra file `.jar` (Java 21)
```bash
gradle build
```
File `.jar` hoàn chỉnh sẽ nằm tại `build/libs/EcoSword-1.1.0.jar`.
