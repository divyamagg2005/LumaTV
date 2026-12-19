import javax.imageio.ImageIO;
import com.google.zxing.*;
import com.google.zxing.common.*;
class ReadQr {
 public static void main(String[] args)throws Exception{
  var im=ImageIO.read(new java.io.File(args[0]));
  int w=im.getWidth(),h=im.getHeight();
  var src=new RGBLuminanceSource(w,h,im.getRGB(0,0,w,h,null,0,w));
  String value=new com.google.zxing.qrcode.QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(src))).getText();
  if(!value.equals(args[1]))throw new Exception("Unexpected URL");
  System.out.println("Verified QR "+value);
 }
}