"""SeaweedFS S3-compatible client.

SeaweedFS exposes an S3-compatible API (by default on port 8333 when started
with `weed s3`). Because it speaks the S3 protocol, we can talk to it using the
standard AWS SDK for Python (`boto3`) simply by pointing the client at the
custom endpoint URL instead of the real AWS endpoints.

This module wraps the common bucket/object operations behind a small,
readable class and exposes a CLI so it can be used both as a library and a
command-line tool.

Usage examples (from the `learning-python` directory):

    python -m src.s3.seaweedfs_s3_client create-bucket my-bucket
    python -m src.s3.seaweedfs_s3_client list-buckets
    python -m src.s3.seaweedfs_s3_client put my-bucket ./notes.txt
    python -m src.s3.seaweedfs_s3_client put my-bucket ./notes.txt --key docs/notes.txt
    python -m src.s3.seaweedfs_s3_client list my-bucket
    python -m src.s3.seaweedfs_s3_client get my-bucket docs/notes.txt ./downloaded.txt
    python -m src.s3.seaweedfs_s3_client delete my-bucket docs/notes.txt
    python -m src.s3.seaweedfs_s3_client delete-bucket my-bucket

Connection settings are read from CLI flags or environment variables:

    S3_ENDPOINT_URL   (default: http://localhost:8333)
    S3_ACCESS_KEY     (default: any  -> SeaweedFS allows anonymous by default)
    S3_SECRET_KEY     (default: any)
    S3_REGION         (default: us-east-1)
"""

from __future__ import annotations

import argparse
import os
import sys
from dataclasses import dataclass
from typing import Iterator, Optional

import boto3
from botocore.client import Config
from botocore.exceptions import ClientError, EndpointConnectionError


DEFAULT_ENDPOINT = "http://localhost:8333"
DEFAULT_REGION = "us-east-1"


@dataclass
class S3Settings:
    """Connection settings for the SeaweedFS S3 endpoint."""

    endpoint_url: str = DEFAULT_ENDPOINT
    access_key: str = "any"
    secret_key: str = "any"
    region: str = DEFAULT_REGION

    @classmethod
    def from_env(cls) -> "S3Settings":
        """Build settings from environment variables, falling back to defaults.

        SeaweedFS by default does not enforce credentials, so we send dummy
        keys ("any") unless the user configured real ones. boto3 still requires
        *some* credentials to sign the request.
        """
        return cls(
            endpoint_url=os.getenv("S3_ENDPOINT_URL", DEFAULT_ENDPOINT),
            access_key=os.getenv("S3_ACCESS_KEY", "any"),
            secret_key=os.getenv("S3_SECRET_KEY", "any"),
            region=os.getenv("S3_REGION", DEFAULT_REGION),
        )


class SeaweedFSClient:
    """Thin wrapper around a boto3 S3 client pointed at SeaweedFS."""

    def __init__(self, settings: Optional[S3Settings] = None) -> None:
        self.settings = settings or S3Settings.from_env()
        # path-style addressing is required: SeaweedFS does not resolve
        # virtual-hosted-style URLs like `bucket.localhost`.
        self.client = boto3.client(
            "s3",
            endpoint_url=self.settings.endpoint_url,
            aws_access_key_id=self.settings.access_key,
            aws_secret_access_key=self.settings.secret_key,
            region_name=self.settings.region,
            config=Config(signature_version="s3v4", s3={"addressing_style": "path"}),
        )

    # ----- bucket operations ------------------------------------------------

    def create_bucket(self, bucket: str) -> None:
        self.client.create_bucket(Bucket=bucket)
        print(f"created bucket: {bucket}")

    def list_buckets(self) -> list[str]:
        response = self.client.list_buckets()
        names = [b["Name"] for b in response.get("Buckets", [])]
        for name in names:
            print(name)
        if not names:
            print("(no buckets)")
        return names

    def delete_bucket(self, bucket: str, *, force: bool = False) -> None:
        if force:
            for key in self.list_objects(bucket, quiet=True):
                self.client.delete_object(Bucket=bucket, Key=key)
        self.client.delete_bucket(Bucket=bucket)
        print(f"deleted bucket: {bucket}")

    # ----- object operations ------------------------------------------------

    def put_object(self, bucket: str, file_path: str, key: Optional[str] = None) -> str:
        object_key = key or os.path.basename(file_path)
        self.client.upload_file(file_path, bucket, object_key)
        print(f"uploaded {file_path} -> s3://{bucket}/{object_key}")
        return object_key

    def get_object(self, bucket: str, key: str, dest_path: str) -> None:
        dest_dir = os.path.dirname(os.path.abspath(dest_path))
        os.makedirs(dest_dir, exist_ok=True)
        self.client.download_file(bucket, key, dest_path)
        print(f"downloaded s3://{bucket}/{key} -> {dest_path}")

    def list_objects(self, bucket: str, *, prefix: str = "", quiet: bool = False) -> list[str]:
        keys = list(self._iter_object_keys(bucket, prefix=prefix))
        if not quiet:
            for key in keys:
                print(key)
            if not keys:
                print("(no objects)")
        return keys

    def delete_object(self, bucket: str, key: str) -> None:
        self.client.delete_object(Bucket=bucket, Key=key)
        print(f"deleted s3://{bucket}/{key}")

    def _iter_object_keys(self, bucket: str, *, prefix: str = "") -> Iterator[str]:
        """Yield every object key, transparently handling pagination."""
        paginator = self.client.get_paginator("list_objects_v2")
        for page in paginator.paginate(Bucket=bucket, Prefix=prefix):
            for obj in page.get("Contents", []):
                yield obj["Key"]


def _build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        description="Manage buckets and objects on a SeaweedFS S3-compatible endpoint.",
    )
    parser.add_argument(
        "--endpoint",
        default=os.getenv("S3_ENDPOINT_URL", DEFAULT_ENDPOINT),
        help=f"S3 endpoint URL (default: {DEFAULT_ENDPOINT})",
    )
    parser.add_argument("--access-key", default=os.getenv("S3_ACCESS_KEY", "any"))
    parser.add_argument("--secret-key", default=os.getenv("S3_SECRET_KEY", "any"))
    parser.add_argument("--region", default=os.getenv("S3_REGION", DEFAULT_REGION))

    sub = parser.add_subparsers(dest="command", required=True)

    p = sub.add_parser("create-bucket", help="create a bucket")
    p.add_argument("bucket")

    sub.add_parser("list-buckets", help="list all buckets")

    p = sub.add_parser("delete-bucket", help="delete a bucket")
    p.add_argument("bucket")
    p.add_argument("--force", action="store_true", help="delete all objects first")

    p = sub.add_parser("put", help="upload a file as an object")
    p.add_argument("bucket")
    p.add_argument("file_path")
    p.add_argument("--key", help="object key (defaults to the file name)")

    p = sub.add_parser("get", help="download an object to a file")
    p.add_argument("bucket")
    p.add_argument("key")
    p.add_argument("dest_path")

    p = sub.add_parser("list", help="list objects in a bucket")
    p.add_argument("bucket")
    p.add_argument("--prefix", default="", help="only list keys with this prefix")

    p = sub.add_parser("delete", help="delete an object")
    p.add_argument("bucket")
    p.add_argument("key")

    return parser


def _dispatch(args: argparse.Namespace, client: SeaweedFSClient) -> None:
    if args.command == "create-bucket":
        client.create_bucket(args.bucket)
    elif args.command == "list-buckets":
        client.list_buckets()
    elif args.command == "delete-bucket":
        client.delete_bucket(args.bucket, force=args.force)
    elif args.command == "put":
        client.put_object(args.bucket, args.file_path, key=args.key)
    elif args.command == "get":
        client.get_object(args.bucket, args.key, args.dest_path)
    elif args.command == "list":
        client.list_objects(args.bucket, prefix=args.prefix)
    elif args.command == "delete":
        client.delete_object(args.bucket, args.key)


def main(argv: Optional[list[str]] = None) -> int:
    args = _build_parser().parse_args(argv)
    settings = S3Settings(
        endpoint_url=args.endpoint,
        access_key=args.access_key,
        secret_key=args.secret_key,
        region=args.region,
    )
    client = SeaweedFSClient(settings)

    try:
        _dispatch(args, client)
    except EndpointConnectionError:
        print(
            f"error: could not reach S3 endpoint at {settings.endpoint_url}. "
            "Is SeaweedFS running (weed s3 -port=8333)?",
            file=sys.stderr,
        )
        return 2
    except ClientError as exc:
        # S3 returns structured errors; surface the code/message clearly.
        error = exc.response.get("Error", {})
        print(
            f"error: {error.get('Code', 'Unknown')}: {error.get('Message', str(exc))}",
            file=sys.stderr,
        )
        return 1

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
