*   The customer uploads file through S3 presigned url, 
    S3 stores the file under object key, regardless of the file’s original name. Later, file-processing service uses the bucket and stored object key to read it.
  
* Spring Cloud AWS obtains credentials from its configured credentials provider.
  * Local development: an AWS profile or environment credentials.
  * ECS: Select IAM role as the Task role in the ECS task definition.
  * EKS: Pod Identity or IRSA.
*   S3Template uses those credentials to sign the PUT request locally. 
*   The customer uploads using the signed URL.
*   S3 verifies the signature, expiry, and permissions of the signing identity.

    
#####  
* A presigned PUT URL can be called more than once before it expires. So we need to manage it. 
  Whether we accept or we use old.
* Enable bucket versioning
  In AWS S3, open your bucket → Properties → Bucket Versioning → Enable.
