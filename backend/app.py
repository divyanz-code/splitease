"""
SplitEase Backend - Flask Application Factory
"""
import os
from flask import Flask, send_from_directory
from flask_cors import CORS

from config import config
from extensions import db, migrate, jwt


def create_app(config_name=None):
    """Application factory pattern."""
    if config_name is None:
        config_name = os.environ.get('FLASK_ENV', 'development')

    # Serve the web app from ../webapp directory
    webapp_dir = os.path.join(os.path.dirname(__file__), '..', 'webapp')
    app = Flask(__name__, static_folder=webapp_dir, static_url_path='')
    app.config.from_object(config[config_name])

    # Initialize extensions
    db.init_app(app)
    migrate.init_app(app, db)
    jwt.init_app(app)
    CORS(app, resources={r"/api/*": {"origins": "*"}})

    # Register blueprints
    from routes.auth import auth_bp
    from routes.groups import groups_bp
    from routes.expenses import expenses_bp
    from routes.balances import balances_bp
    from routes.settlements import settlements_bp

    app.register_blueprint(auth_bp, url_prefix='/api/auth')
    app.register_blueprint(groups_bp, url_prefix='/api/groups')
    app.register_blueprint(expenses_bp, url_prefix='/api')
    app.register_blueprint(balances_bp, url_prefix='/api')
    app.register_blueprint(settlements_bp, url_prefix='/api')

    # Create database tables
    with app.app_context():
        from models import user, group, expense, settlement  # noqa: F401
        db.create_all()

    # Serve web app
    @app.route('/')
    def serve_webapp():
        return send_from_directory(app.static_folder, 'index.html')

    # Health check endpoint
    @app.route('/api/health')
    def health_check():
        return {'status': 'healthy', 'app': 'SplitEase API', 'version': '1.0.0'}

    return app


if __name__ == '__main__':
    app = create_app()
    app.run(debug=True, host='0.0.0.0', port=5001)
