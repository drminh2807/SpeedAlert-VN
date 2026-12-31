# Cảnh báo tốc độ

**[Tải APK v2.9.1-vn.7 (6,9 MB)](https://github.com/drminh2807/SpeedAlert-VN/releases/download/v2.9.1-vn.7/xyz.hvdw.speedalert.vn.apk)** · [Bản phát hành mới nhất](https://github.com/drminh2807/SpeedAlert-VN/releases/latest)

Cảnh báo tốc độ hiển thị **giới hạn tốc độ của đoạn đường và tốc độ GPS của xe** trên một biển báo nổi khi bạn dùng ứng dụng dẫn đường. Bạn có thể tra cứu giới hạn tốc độ tại Việt Nam ngay cả khi mất mạng. Dữ liệu đã có trong APK, không cần tải bản đồ hay nhập khóa API.

| Dưới ngưỡng cảnh báo | Vượt ngưỡng cảnh báo | Chưa rõ giới hạn |
| :---: | :---: | :---: |
| ![Giới hạn 50, xe chạy 44 km/h](images/vn-normal.png) | ![Giới hạn 50, tốc độ xe 72 km/h hiện màu đỏ](images/vn-over.png) | ![Biển xám có dấu gạch, xe chạy 37 km/h](images/vn-none.png) |

Số trong vòng tròn là giới hạn theo dữ liệu bản đồ. Số bên cạnh là tốc độ GPS và chuyển đỏ khi vượt ngưỡng cảnh báo đã cài đặt. **Dấu gạch trên biển xám** nghĩa là ứng dụng chưa xác định được giới hạn. Đoạn đường đó vẫn có thể có giới hạn tốc độ.

## Cài đặt và sử dụng

1. Trên thiết bị Android 8.1 trở lên, mở tệp `xyz.hvdw.speedalert.vn.apk` để cài đặt. Nếu tự biên dịch, dùng [APK tạo từ mã nguồn](#biên-dịch-và-kiểm-tra).
2. Mở **Cảnh báo tốc độ**. Chọn **Chính xác → Khi dùng ứng dụng**. Tiếp theo, chọn có cho phép thông báo hay không và cấp quyền **Hiển thị trên ứng dụng khác** để xem biển nổi. Không cần chọn vị trí mọi lúc.
3. Bấm **Bắt đầu**, chờ điện thoại nhận tín hiệu GPS rồi mở ứng dụng dẫn đường. Trước khi lái xe, kéo biển báo đến vị trí không che chỉ dẫn.
4. Để tắt cảnh báo, mở lại Cảnh báo tốc độ và bấm **Dừng**.

Bản VN có mã ứng dụng riêng `xyz.hvdw.speedalert.vn` nên cài được song song với [SpeedAlert gốc](https://github.com/hvdwolf/SpeedAlert/tree/2ec8993037c280fa95f0516a96ab4dbc927b047d). APK do dự án gốc phát hành không cập nhật bản VN.

## Ưu tiên Goong (tùy chọn)

Goong mặc định tắt. Để dùng [Goong Speed Limit](https://help.goong.io/kb/rest-api/speed-limit/speed-limit-canh-bao-gioi-han-toc-do/), bạn cần khóa được Goong cấp quyền cho dịch vụ này.

1. Mở **Tùy chọn → Settings → Thêm API key Goong**.
2. Nhập khóa, chọn **Lưu và bật**. Khi ứng dụng nhận diện Việt Nam (mặc định nếu chưa biết quốc gia), mỗi lần tra cứu sẽ gửi tọa độ GPS và hướng di chuyển nếu có tới Goong. Các lượt gọi có thể phát sinh phí theo gói của bạn.
3. Tắt **Ưu tiên Goong tại Việt Nam** để ngừng gửi yêu cầu mà vẫn giữ khóa. Chọn **Đổi hoặc xóa API key Goong → Xóa khóa** để gỡ khóa khỏi máy.

Khóa API được mã hóa bằng AES-GCM với khóa bảo vệ trong Android Keystore. Tệp đã mã hóa nằm trong thư mục riêng không sao lưu. Bạn cần nhập lại khóa khi cài mới. Không đưa khóa vào mã nguồn hoặc báo lỗi công khai.

Nếu Goong không khả dụng, trả về điểm cách vị trí GPS hơn 50 m hoặc chưa xác định được chiều đi khi giới hạn hai chiều khác nhau, ứng dụng chuyển sang dữ liệu OSM. Nếu cả hai nguồn đều thiếu, biển hiện dấu gạch. Khi mất GPS, tốc độ hiện `--` và ứng dụng tạm dừng tra cứu.

Để giảm số lượt gọi, tăng khoảng thời gian hoặc quãng đường tối thiểu giữa các lần tra trong Settings. Mặc định là 2 giây và 10 m. Khi máy chủ trả HTTP 401, 402, 403 hoặc 429, ứng dụng tạm ngừng gọi Goong 5 phút. Khi lỗi kết nối, thời gian chờ là 30 giây.

## Khi biển báo không hiện hoặc hiển thị sai

- **Đã từ chối vị trí hoặc chỉ cấp vị trí gần đúng** — Bấm **Bắt đầu** để cấp lại quyền. Nếu Android không hỏi lại, vào **Cài đặt → Ứng dụng → Cảnh báo tốc độ → Quyền → Vị trí** và bật vị trí chính xác.
- **Không thấy biển nổi** — Kiểm tra quyền hiển thị trên ứng dụng khác và bật **Hiện tốc độ nổi** cùng **Hiện biển báo tốc độ** trong cài đặt.
- **Biển nổi biến mất khi chuyển ứng dụng** — Kiểm tra quyền vị trí chính xác và giới hạn sử dụng pin của Cảnh báo tốc độ.
- **Biển xám dù GPS đang hoạt động** — Đoạn đường có thể thiếu dữ liệu tốc độ. Ở Việt Nam, ứng dụng không gọi Overpass hay suy đoán giới hạn từ tốc độ xe.
- **Giới hạn khác biển báo thực tế** — GPS có thể nhận nhầm đường song hành hoặc cầu vượt. Dữ liệu cũng có thể thiếu biển tạm hoặc quy định theo làn và loại xe. **Luôn tuân theo biển báo tại chỗ.**

## Phạm vi dữ liệu offline

Bản tích hợp tháng 12/2026 có **42.363 bản ghi tốc độ**. Con số này không cho biết số km được bao phủ hay thời điểm từng biển báo được kiểm tra ngoài thực địa. Nếu bạn đã cài tệp dữ liệu Việt Nam riêng trong thư mục media của ứng dụng, Cảnh báo tốc độ ưu tiên tệp đó.

Dữ liệu camera cần tải riêng. Các tính năng như kiểm tra cập nhật, nhận diện quốc gia và tra cứu ngoài Việt Nam có thể dùng mạng.

Các ảnh trên được chụp khi thử APK trên máy ảo Android với GPS mô phỏng và mạng đã tắt. Thử nghiệm xác nhận cách hiển thị và tra cứu offline, chưa kiểm chứng độ chính xác trên đường thực tế.

## Biên dịch và kiểm tra

Cài JDK 17, Android SDK Platform 34, Build Tools 35.0.0 và đặt biến `ANDROID_HOME` trỏ đến Android SDK. Chạy từ thư mục gốc của dự án.

```sh
./gradlew assembleDebug
python3 tools/check_vn.py app/build/outputs/apk/debug/app-debug.apk
```

APK được tạo tại `app/build/outputs/apk/debug/app-debug.apk`. Lệnh Python kiểm tra cơ sở dữ liệu và đối chiếu tệp trong APK với bản đi kèm mã nguồn.

## Dữ liệu và giấy phép

- Biểu tượng dùng [ảnh SVG gốc](images/P127-60.svg) của [biển P.127–60 Việt Nam](https://commons.wikimedia.org/wiki/File:Vietnam_road_sign_P127-60.svg) trên Wikimedia Commons (Chính phủ Việt Nam, Fry1989 và มองโกเลีย๔๔). Ảnh màu được xuất nguyên mẫu sang PNG. Bản đơn sắc dùng đường nét từ SVG gốc và nền trong suốt. Các biểu tượng này dùng giấy phép [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).

- Mã nguồn giữ [giấy phép MIT](LICENSE) của HvdWolf.
- Tệp `app/src/main/assets/vn.sqlite` là bản giải nén nguyên trạng từ [SpeedAlert_Databases của HvdWolf, asia-202612](https://github.com/hvdwolf/SpeedAlert_Databases/releases/tag/asia-202612), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
- Dữ liệu đường © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), [ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/). Giấy phép MIT của ứng dụng không thay thế giấy phép dữ liệu.
