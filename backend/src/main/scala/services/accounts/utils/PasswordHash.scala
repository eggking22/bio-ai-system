package services.accounts.utils
import java.security.{SecureRandom,MessageDigest}
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
/** 使用 JDK 标准 PBKDF2 实现；随机盐与参数随哈希保存。 */
object PasswordHash:
  private val random = new SecureRandom()
  private def derive(password: String,salt: Array[Byte],rounds: Int): Array[Byte] =
    val spec=new PBEKeySpec(password.toCharArray,salt,rounds,256)
    try SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded
    finally spec.clearPassword()
  private[accounts] def hash(password: String): String =
    val salt=new Array[Byte](16); random.nextBytes(salt)
    "pbkdf2-sha256:600000:"+Base64.getEncoder.encodeToString(salt)+":"+Base64.getEncoder.encodeToString(derive(password,salt,600000))
  private[accounts] def verify(password: String,encoded: String): Boolean =
    val parts=encoded.split(":")
    parts.length==4 && parts(0)=="pbkdf2-sha256" &&
      MessageDigest.isEqual(derive(password,Base64.getDecoder.decode(parts(2)),parts(1).toInt),Base64.getDecoder.decode(parts(3)))

